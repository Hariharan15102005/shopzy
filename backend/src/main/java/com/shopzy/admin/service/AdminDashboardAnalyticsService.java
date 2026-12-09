package com.shopzy.admin.service;

import com.shopzy.admin.dto.AdminDtos.AdminDashboardDto;
import com.shopzy.admin.dto.AdminDtos.AdminReportSummaryDto;
import com.shopzy.admin.dto.AdminDtos.BestSellerDto;
import com.shopzy.admin.dto.AdminDtos.CategoryPerformanceDto;
import com.shopzy.admin.dto.AdminDtos.RevenuePointDto;
import com.shopzy.admin.dto.AdminDtos.SalesAnalyticsDto;
import com.shopzy.catalog.entity.Product;
import com.shopzy.catalog.repository.ProductRepository;
import com.shopzy.category.entity.Category;
import com.shopzy.coupon.entity.Coupon;
import com.shopzy.coupon.repository.CouponRepository;
import com.shopzy.inventory.dto.InventoryDto;
import com.shopzy.inventory.entity.Inventory;
import com.shopzy.inventory.repository.InventoryRepository;
import com.shopzy.inventory.service.InventoryService;
import com.shopzy.order.dto.OrderSummaryDto;
import com.shopzy.order.entity.Order;
import com.shopzy.order.entity.OrderItem;
import com.shopzy.order.entity.OrderStatus;
import com.shopzy.order.mapper.OrderMapper;
import com.shopzy.order.repository.OrderRepository;
import com.shopzy.payment.entity.Payment;
import com.shopzy.payment.entity.Refund;
import com.shopzy.payment.repository.PaymentRepository;
import com.shopzy.payment.repository.RefundRepository;
import com.shopzy.shipment.entity.Shipment;
import com.shopzy.shipment.repository.ShipmentRepository;
import com.shopzy.user.repository.UserRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AdminDashboardAnalyticsService {

    private static final Set<OrderStatus> EXCLUDED_REVENUE_STATUSES =
            EnumSet.of(OrderStatus.CANCELLED, OrderStatus.REFUNDED);
    private static final Set<OrderStatus> PENDING_STATUSES =
            EnumSet.of(OrderStatus.PENDING, OrderStatus.CONFIRMED, OrderStatus.PROCESSING);
    private static final DateTimeFormatter DAY_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneOffset.UTC);

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final InventoryService inventoryService;
    private final PaymentRepository paymentRepository;
    private final ShipmentRepository shipmentRepository;
    private final RefundRepository refundRepository;
    private final CouponRepository couponRepository;
    private final OrderMapper orderMapper;

    public AdminDashboardAnalyticsService(
            OrderRepository orderRepository,
            UserRepository userRepository,
            ProductRepository productRepository,
            InventoryRepository inventoryRepository,
            InventoryService inventoryService,
            PaymentRepository paymentRepository,
            ShipmentRepository shipmentRepository,
            RefundRepository refundRepository,
            CouponRepository couponRepository,
            OrderMapper orderMapper
    ) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
        this.inventoryService = inventoryService;
        this.paymentRepository = paymentRepository;
        this.shipmentRepository = shipmentRepository;
        this.refundRepository = refundRepository;
        this.couponRepository = couponRepository;
        this.orderMapper = orderMapper;
    }

    public AdminDashboardDto getDashboard() {
        List<Order> allOrders = orderRepository.findAllByOrderByCreatedAtDescIdDesc();
        BigDecimal totalRevenue = computeRevenue(allOrders);
        long pendingOrders = allOrders.stream().filter(o -> PENDING_STATUSES.contains(o.getStatus())).count();

        var lowStockPage = inventoryRepository.findLowStockItems(PageRequest.of(0, 8));
        List<InventoryDto> lowStockProducts = lowStockPage.getContent().stream()
                .map(inventoryService::toDto)
                .toList();

        List<BestSellerDto> bestSelling = productRepository
                .findTop8ByActiveTrueOrderBySoldCountDescRatingAverageDesc()
                .stream()
                .map(this::toBestSeller)
                .toList();

        List<Order> recentSlice = allOrders.stream().limit(8).toList();
        List<Long> recentOrderIds = recentSlice.stream().map(Order::getId).toList();
        Map<Long, Payment> paymentsByOrderId = recentOrderIds.isEmpty()
                ? Map.of()
                : paymentRepository.findByOrderIdIn(recentOrderIds).stream()
                        .collect(Collectors.toMap(p -> p.getOrder().getId(), Function.identity(), (a, b) -> a));
        Map<Long, Shipment> shipmentsByOrderId = recentOrderIds.isEmpty()
                ? Map.of()
                : shipmentRepository.findByOrderIdIn(recentOrderIds).stream()
                        .collect(Collectors.toMap(s -> s.getOrder().getId(), Function.identity(), (a, b) -> a));

        List<OrderSummaryDto> recentOrders = recentSlice.stream()
                .map(o -> orderMapper.toSummaryDto(
                        o,
                        paymentsByOrderId.get(o.getId()),
                        shipmentsByOrderId.get(o.getId())
                ))
                .toList();

        return new AdminDashboardDto(
                totalRevenue,
                allOrders.size(),
                userRepository.count(),
                productRepository.count(),
                pendingOrders,
                lowStockPage.getTotalElements(),
                lowStockProducts,
                bestSelling,
                recentOrders,
                buildRevenueSeries(allOrders),
                buildCategoryPerformance(allOrders)
        );
    }

    public SalesAnalyticsDto getAnalytics() {
        List<Order> allOrders = orderRepository.findAllByOrderByCreatedAtDescIdDesc();
        List<Order> revenueOrders = allOrders.stream()
                .filter(o -> !EXCLUDED_REVENUE_STATUSES.contains(o.getStatus()))
                .toList();

        BigDecimal grossRevenue = computeRevenue(allOrders);
        BigDecimal totalTax = revenueOrders.stream()
                .map(Order::getTaxAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalDiscounts = revenueOrders.stream()
                .map(Order::getCouponDiscount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal aov = revenueOrders.isEmpty()
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : grossRevenue.divide(BigDecimal.valueOf(revenueOrders.size()), 2, RoundingMode.HALF_UP);

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (OrderStatus s : OrderStatus.values()) {
            byStatus.put(s.name(), 0L);
        }
        allOrders.forEach(o -> byStatus.merge(o.getStatus().name(), 1L, Long::sum));

        Map<String, Long> byPayment = new LinkedHashMap<>();
        allOrders.forEach(o -> byPayment.merge(o.getPaymentMethod(), 1L, Long::sum));

        List<BestSellerDto> topProducts = productRepository
                .findTop8ByActiveTrueOrderBySoldCountDescRatingAverageDesc()
                .stream()
                .map(this::toBestSeller)
                .toList();

        return new SalesAnalyticsDto(
                grossRevenue,
                totalTax,
                totalDiscounts,
                aov,
                allOrders.size(),
                byStatus,
                byPayment,
                buildRevenueSeries(allOrders),
                buildCategoryPerformance(allOrders),
                topProducts
        );
    }

    public AdminReportSummaryDto getReportSummary() {
        List<Order> allOrders = orderRepository.findAllByOrderByCreatedAtDescIdDesc();
        BigDecimal totalRevenue = computeRevenue(allOrders);
        BigDecimal totalTax = allOrders.stream()
                .filter(o -> !EXCLUDED_REVENUE_STATUSES.contains(o.getStatus()))
                .map(Order::getTaxAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalRefunds = refundRepository.findAll().stream()
                .map(Refund::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        long completedOrders = allOrders.stream().filter(o -> o.getStatus() == OrderStatus.DELIVERED).count();
        long cancelledOrRefunded = allOrders.stream()
                .filter(o -> EXCLUDED_REVENUE_STATUSES.contains(o.getStatus()))
                .count();

        List<Inventory> allInv = inventoryRepository.findAll();
        long totalUnits = allInv.stream().mapToLong(Inventory::getAvailableStock).sum();
        BigDecimal valuation = allInv.stream()
                .map(inv -> inv.getProduct().getPrice().multiply(BigDecimal.valueOf(inv.getAvailableStock())))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        long lowStockCount = allInv.stream().filter(Inventory::isLowStock).count();
        long redemptions = couponRepository.findAll().stream().mapToLong(Coupon::getUsedCount).sum();

        return new AdminReportSummaryDto(
                Instant.now(),
                totalRevenue,
                totalTax,
                totalRefunds,
                allOrders.size(),
                completedOrders,
                cancelledOrRefunded,
                totalUnits,
                valuation,
                lowStockCount,
                redemptions
        );
    }

    public String exportOrdersCsv() {
        List<Order> allOrders = orderRepository.findAllByOrderByCreatedAtDescIdDesc();
        StringBuilder sb = new StringBuilder();
        sb.append("OrderReference,CustomerEmail,Status,PaymentMethod,DeliveryOption,Subtotal,CouponDiscount,TaxAmount,ShippingFee,GrandTotal,CreatedAt\n");
        for (Order o : allOrders) {
            sb.append(csv(o.getOrderReference())).append(',')
                    .append(csv(o.getUser().getEmail())).append(',')
                    .append(csv(o.getStatus().name())).append(',')
                    .append(csv(o.getPaymentMethod())).append(',')
                    .append(csv(o.getDeliveryOption().name())).append(',')
                    .append(o.getSubtotal()).append(',')
                    .append(o.getCouponDiscount()).append(',')
                    .append(o.getTaxAmount()).append(',')
                    .append(o.getShippingFee()).append(',')
                    .append(o.getGrandTotal()).append(',')
                    .append(csv(o.getCreatedAt().toString())).append('\n');
        }
        return sb.toString();
    }

    private BigDecimal computeRevenue(List<Order> orders) {
        return orders.stream()
                .filter(o -> !EXCLUDED_REVENUE_STATUSES.contains(o.getStatus()))
                .map(Order::getGrandTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private List<RevenuePointDto> buildRevenueSeries(List<Order> orders) {
        Map<String, List<Order>> grouped = new TreeMap<>();
        for (Order o : orders) {
            if (!EXCLUDED_REVENUE_STATUSES.contains(o.getStatus())) {
                String day = DAY_FMT.format(o.getCreatedAt());
                grouped.computeIfAbsent(day, k -> new java.util.ArrayList<>()).add(o);
            }
        }
        return grouped.entrySet().stream()
                .map(e -> new RevenuePointDto(
                        e.getKey(),
                        e.getValue().stream().map(Order::getGrandTotal).reduce(BigDecimal.ZERO, BigDecimal::add),
                        e.getValue().size()
                ))
                .toList();
    }

    private List<CategoryPerformanceDto> buildCategoryPerformance(List<Order> orders) {
        Map<Long, CategoryAccumulator> map = new LinkedHashMap<>();
        for (Order o : orders) {
            if (EXCLUDED_REVENUE_STATUSES.contains(o.getStatus())) continue;
            for (OrderItem item : o.getItems()) {
                Category cat = item.getProduct().getCategory();
                Category root = cat.getParent() != null ? cat.getParent() : cat;
                CategoryAccumulator acc = map.computeIfAbsent(
                        root.getId(),
                        id -> new CategoryAccumulator(root.getId(), root.getName(), root.getSlug())
                );
                acc.units += item.getQuantity();
                acc.orderIds.add(o.getId());
                acc.revenue = acc.revenue.add(item.getLineTotal());
            }
        }
        return map.values().stream()
                .sorted(Comparator.comparing((CategoryAccumulator a) -> a.revenue).reversed())
                .map(a -> new CategoryPerformanceDto(
                        a.id,
                        a.name,
                        a.slug,
                        a.units,
                        a.orderIds.size(),
                        a.revenue.setScale(2, RoundingMode.HALF_UP)
                ))
                .toList();
    }

    private BestSellerDto toBestSeller(Product p) {
        return new BestSellerDto(
                p.getId(),
                p.getSku(),
                p.getName(),
                p.getSlug(),
                p.getCategory().getName(),
                p.getPrice(),
                p.getSoldCount(),
                p.getStockQuantity(),
                p.getRatingAverage()
        );
    }

    private String csv(String value) {
        if (value == null) return "";
        String sanitized = value;
        if (!sanitized.isEmpty()) {
            char first = sanitized.charAt(0);
            if (first == '=' || first == '+' || first == '-' || first == '@' || first == '\t' || first == '\r') {
                sanitized = "'" + sanitized;
            }
        }
        String escaped = sanitized.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }

    private static class CategoryAccumulator {
        final Long id;
        final String name;
        final String slug;
        long units = 0;
        final Set<Long> orderIds = new java.util.HashSet<>();
        BigDecimal revenue = BigDecimal.ZERO;

        CategoryAccumulator(Long id, String name, String slug) {
            this.id = id;
            this.name = name;
            this.slug = slug;
        }
    }
}
