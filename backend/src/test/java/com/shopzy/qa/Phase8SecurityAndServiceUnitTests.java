package com.shopzy.qa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.shopzy.admin.dto.AdminDtos.AdminDashboardDto;
import com.shopzy.admin.dto.AdminDtos.AdminProductDto;
import com.shopzy.admin.dto.AdminRequests.ProductUpsertRequest;
import com.shopzy.admin.service.AdminCatalogService;
import com.shopzy.admin.service.AdminDashboardAnalyticsService;
import com.shopzy.admin.service.AuditLogService;
import com.shopzy.brand.entity.Brand;
import com.shopzy.brand.repository.BrandRepository;
import com.shopzy.catalog.entity.Product;
import com.shopzy.catalog.repository.ProductRepository;
import com.shopzy.category.entity.Category;
import com.shopzy.category.repository.CategoryRepository;
import com.shopzy.coupon.repository.CouponRepository;
import com.shopzy.exception.ConflictException;
import com.shopzy.exception.GlobalExceptionHandler;
import com.shopzy.exception.PaymentFailedException;
import com.shopzy.exception.ResourceNotFoundException;
import com.shopzy.exception.UnauthorizedException;
import com.shopzy.inventory.entity.Inventory;
import com.shopzy.inventory.repository.InventoryRepository;
import com.shopzy.inventory.repository.InventoryTransactionRepository;
import com.shopzy.inventory.service.InventoryService;
import com.shopzy.order.entity.DeliveryOption;
import com.shopzy.order.entity.Order;
import com.shopzy.order.entity.OrderStatus;
import com.shopzy.order.mapper.OrderMapper;
import com.shopzy.order.repository.OrderRepository;
import com.shopzy.payment.repository.PaymentRepository;
import com.shopzy.payment.repository.RefundRepository;
import com.shopzy.security.JwtProperties;
import com.shopzy.security.JwtService;
import com.shopzy.security.ShopzyUserDetails;
import com.shopzy.shipment.repository.ShipmentRepository;
import com.shopzy.user.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class Phase8SecurityAndServiceUnitTests {

    @Mock private OrderRepository orderRepository;
    @Mock private com.shopzy.user.repository.UserRepository userRepository;
    @Mock private ProductRepository productRepository;
    @Mock private InventoryRepository inventoryRepository;
    @Mock private InventoryTransactionRepository inventoryTransactionRepository;
    @Mock private InventoryService inventoryService;
    @Mock private PaymentRepository paymentRepository;
    @Mock private ShipmentRepository shipmentRepository;
    @Mock private RefundRepository refundRepository;
    @Mock private CouponRepository couponRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private BrandRepository brandRepository;
    @Mock private AuditLogService auditLogService;

    @Test
    void jwtServiceEnforcesSecretLengthOutsideDevAndRejectsTamperedTokens() {
        MockEnvironment prodEnv = new MockEnvironment().withProperty("dummy", "1");
        prodEnv.setActiveProfiles("prod");

        JwtProperties missingSecret = new JwtProperties("", 900000, 604800000, "shopzy_rt", true);
        assertThatThrownBy(() -> new JwtService(missingSecret, prodEnv))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("outside dev/test profiles");

        JwtProperties shortSecret = new JwtProperties("too-short-secret", 900000, 604800000, "shopzy_rt", true);
        assertThatThrownBy(() -> new JwtService(shortSecret, prodEnv))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("at least 32 bytes");

        JwtProperties validProps = new JwtProperties(
                "shopzy-super-strong-signing-key-2026-min-32-bytes",
                900000,
                604800000,
                "shopzy_rt",
                false
        );
        JwtService jwtService = new JwtService(validProps, prodEnv);
        String token = jwtService.generateAccessToken(42L, "qa@shopzy.in", List.of("ROLE_CUSTOMER"));
        Claims claims = jwtService.parseAndValidate(token);
        assertThat(claims.getSubject()).isEqualTo("42");
        assertThat(claims.get("email", String.class)).isEqualTo("qa@shopzy.in");

        String tampered = token.substring(0, token.length() - 2) + "xx";
        assertThatThrownBy(() -> jwtService.parseAndValidate(tampered))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void globalExceptionHandlerSanitizesInternalAndForbiddenErrors() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        HttpServletRequest req = mock(HttpServletRequest.class);
        when(req.getRequestURI()).thenReturn("/api/v1/admin/products");

        var notFound = handler.handleNotFound(new ResourceNotFoundException("Missing item"), req);
        assertThat(notFound.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        var conflict = handler.handleConflict(new ConflictException("Duplicate SKU"), req);
        assertThat(conflict.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        var paymentErr = handler.handlePaymentFailed(new PaymentFailedException("Gateway declined"), req);
        assertThat(paymentErr.getStatusCode()).isEqualTo(HttpStatus.PAYMENT_REQUIRED);

        var unauth = handler.handleUnauthorized(new UnauthorizedException("Invalid credentials"), req);
        assertThat(unauth.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);

        var forbidden = handler.handleForbidden(new AccessDeniedException("Role check detail"), req);
        assertThat(forbidden.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(forbidden.getBody().message()).doesNotContain("Role check detail");

        var internal = handler.handleUnexpected(new RuntimeException("SELECT * FROM users failed at constraint X"), req);
        assertThat(internal.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(internal.getBody().message()).isEqualTo("An unexpected internal error occurred");
    }

    @Test
    void analyticsServiceNeutralizesCsvFormulaInjectionAndBatchesOrderLookups() {
        OrderMapper orderMapper = new OrderMapper();
        AdminDashboardAnalyticsService analyticsService = new AdminDashboardAnalyticsService(
                orderRepository, userRepository, productRepository, inventoryRepository,
                inventoryService, paymentRepository, shipmentRepository, refundRepository,
                couponRepository, orderMapper
        );

        User maliciousUser = new User();
        maliciousUser.setEmail("=CMD|'/C calc'!A0@evil.test");

        Order activeOrder = new Order();
        ReflectionTestUtils.setField(activeOrder, "id", 10L);
        ReflectionTestUtils.setField(activeOrder, "createdAt", Instant.parse("2026-12-08T10:00:00Z"));
        activeOrder.setOrderReference("+ORD-FORMULA");
        activeOrder.setUser(maliciousUser);
        activeOrder.setStatus(OrderStatus.CONFIRMED);
        activeOrder.setDeliveryOption(DeliveryOption.STANDARD);
        activeOrder.setPaymentMethod("COD");
        activeOrder.setSubtotal(new BigDecimal("1000.00"));
        activeOrder.setCouponDiscount(BigDecimal.ZERO);
        activeOrder.setTaxAmount(new BigDecimal("180.00"));
        activeOrder.setShippingFee(BigDecimal.ZERO);
        activeOrder.setGrandTotal(new BigDecimal("1180.00"));

        Order cancelledOrder = new Order();
        ReflectionTestUtils.setField(cancelledOrder, "id", 11L);
        ReflectionTestUtils.setField(cancelledOrder, "createdAt", Instant.parse("2026-12-08T10:05:00Z"));
        cancelledOrder.setOrderReference("ORD-CANCELLED");
        cancelledOrder.setUser(maliciousUser);
        cancelledOrder.setStatus(OrderStatus.CANCELLED);
        cancelledOrder.setDeliveryOption(DeliveryOption.EXPRESS);
        cancelledOrder.setPaymentMethod("COD");
        cancelledOrder.setSubtotal(new BigDecimal("500.00"));
        cancelledOrder.setCouponDiscount(BigDecimal.ZERO);
        cancelledOrder.setTaxAmount(new BigDecimal("90.00"));
        cancelledOrder.setShippingFee(new BigDecimal("99.00"));
        cancelledOrder.setGrandTotal(new BigDecimal("689.00"));

        when(orderRepository.findAllByOrderByCreatedAtDescIdDesc()).thenReturn(List.of(activeOrder, cancelledOrder));

        String csv = analyticsService.exportOrdersCsv();
        assertThat(csv).contains("\"'=CMD|'/C calc'!A0@evil.test\"");
        assertThat(csv).contains("\"'+ORD-FORMULA\"");

        when(inventoryRepository.findLowStockItems(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.<Inventory>of()));
        when(productRepository.findTop8ByActiveTrueOrderBySoldCountDescRatingAverageDesc()).thenReturn(List.of());
        when(paymentRepository.findByOrderIdIn(anyList())).thenReturn(List.of());
        when(shipmentRepository.findByOrderIdIn(anyList())).thenReturn(List.of());
        when(userRepository.count()).thenReturn(1L);
        when(productRepository.count()).thenReturn(2L);

        AdminDashboardDto dashboard = analyticsService.getDashboard();
        assertThat(dashboard.totalRevenue()).isEqualByComparingTo("1180.00");
        verify(paymentRepository).findByOrderIdIn(List.of(10L, 11L));
        verify(shipmentRepository).findByOrderIdIn(List.of(10L, 11L));
        verify(paymentRepository, never()).findByOrderId(any());
        verify(shipmentRepository, never()).findByOrderId(any());
    }

    @Test
    void adminCatalogServiceCreatesSynchronizedInventoryAndAuditLogs() {
        AdminCatalogService catalogService = new AdminCatalogService(
                productRepository, categoryRepository, brandRepository,
                inventoryRepository, inventoryTransactionRepository,
                inventoryService, auditLogService
        );

        ProductUpsertRequest req = new ProductUpsertRequest(
                "qa-sku-1", "QA Wireless Mouse", "qa-wireless-mouse",
                2L, 3L, "Ergonomic wireless mouse", "Precision 4000 DPI sensor",
                new BigDecimal("1999.00"), new BigDecimal("2499.00"),
                15, false, false, true, true, "New", "1 Year", "10 Days",
                "https://example.com/mouse.jpg", true
        );

        when(productRepository.existsBySkuIgnoreCase("QA-SKU-1")).thenReturn(false);
        when(productRepository.existsBySlugIgnoreCase("qa-wireless-mouse")).thenReturn(false);

        Brand brand = new Brand();
        ReflectionTestUtils.setField(brand, "id", 2L);
        brand.setName("LogiTest");
        Category category = new Category();
        ReflectionTestUtils.setField(category, "id", 3L);
        category.setName("Accessories");
        when(brandRepository.findById(2L)).thenReturn(Optional.of(brand));
        when(categoryRepository.findById(3L)).thenReturn(Optional.of(category));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> {
            Product p = inv.getArgument(0);
            ReflectionTestUtils.setField(p, "id", 88L);
            return p;
        });
        when(inventoryRepository.save(any(Inventory.class))).thenAnswer(inv -> inv.getArgument(0));

        ShopzyUserDetails actor = mock(ShopzyUserDetails.class);
        when(actor.getUserId()).thenReturn(1L);

        AdminProductDto created = catalogService.createProduct(req, actor);
        assertThat(created.sku()).isEqualTo("QA-SKU-1");
        assertThat(created.discountPercent()).isEqualTo(20);

        ArgumentCaptor<Inventory> invCaptor = ArgumentCaptor.forClass(Inventory.class);
        verify(inventoryRepository).save(invCaptor.capture());
        assertThat(invCaptor.getValue().getAvailableStock()).isEqualTo(15);
        verify(inventoryTransactionRepository).save(any());
        verify(auditLogService).record(actor, "PRODUCT_CREATED", "PRODUCT", "88", "Created product QA-SKU-1 (QA Wireless Mouse)");
    }
}
