package com.shopzy.order.service;

import com.shopzy.admin.service.StorePricingSettingsService;
import com.shopzy.admin.service.StorePricingSettingsService.PricingSettings;
import com.shopzy.address.entity.Address;
import com.shopzy.address.repository.AddressRepository;
import com.shopzy.cart.entity.Cart;
import com.shopzy.cart.entity.CartItem;
import com.shopzy.cart.repository.CartRepository;
import com.shopzy.catalog.entity.Product;
import com.shopzy.catalog.entity.ProductVariant;
import com.shopzy.category.entity.Category;
import com.shopzy.coupon.dto.CouponEvaluationResult;
import com.shopzy.coupon.entity.Coupon;
import com.shopzy.coupon.service.CouponService;
import com.shopzy.coupon.service.CouponService.CartLineBasis;
import com.shopzy.exception.ConflictException;
import com.shopzy.exception.ResourceNotFoundException;
import com.shopzy.inventory.dto.InventoryDto;
import com.shopzy.inventory.service.InventoryService;
import com.shopzy.order.dto.CheckoutSummaryDto;
import com.shopzy.order.dto.CheckoutSummaryRequest;
import com.shopzy.order.dto.DeliveryOptionDto;
import com.shopzy.order.dto.OrderDetailDto;
import com.shopzy.order.dto.PlaceOrderRequest;
import com.shopzy.order.entity.DeliveryOption;
import com.shopzy.order.entity.Order;
import com.shopzy.order.entity.OrderItem;
import com.shopzy.order.entity.OrderStatus;
import com.shopzy.order.mapper.OrderMapper;
import com.shopzy.order.repository.OrderRepository;
import com.shopzy.payment.entity.Payment;
import com.shopzy.payment.entity.PaymentMethod;
import com.shopzy.payment.entity.PaymentStatus;
import com.shopzy.payment.service.PaymentService;
import com.shopzy.shipment.entity.Shipment;
import com.shopzy.shipment.entity.ShipmentStatus;
import com.shopzy.shipment.repository.ShipmentRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CheckoutService {

    private static final DateTimeFormatter ORDER_DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    public record PlaceOrderOutcome(OrderDetailDto order, boolean idempotentReplay) {
    }

    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final OrderRepository orderRepository;
    private final ShipmentRepository shipmentRepository;
    private final InventoryService inventoryService;
    private final CouponService couponService;
    private final PaymentService paymentService;
    private final OrderMapper orderMapper;
    private final OrderService orderService;
    private final StorePricingSettingsService storePricingSettingsService;

    public CheckoutService(
            CartRepository cartRepository,
            AddressRepository addressRepository,
            OrderRepository orderRepository,
            ShipmentRepository shipmentRepository,
            InventoryService inventoryService,
            CouponService couponService,
            PaymentService paymentService,
            OrderMapper orderMapper,
            OrderService orderService,
            StorePricingSettingsService storePricingSettingsService
    ) {
        this.cartRepository = cartRepository;
        this.addressRepository = addressRepository;
        this.orderRepository = orderRepository;
        this.shipmentRepository = shipmentRepository;
        this.inventoryService = inventoryService;
        this.couponService = couponService;
        this.paymentService = paymentService;
        this.orderMapper = orderMapper;
        this.orderService = orderService;
        this.storePricingSettingsService = storePricingSettingsService;
    }

    @Transactional(readOnly = true)
    public CheckoutSummaryDto calculateSummary(Long userId, CheckoutSummaryRequest request) {
        Cart cart = cartRepository.findWithItemsByUserId(userId).orElse(null);
        PricingSettings settings = storePricingSettingsService.getPricingSettings();
        DeliveryOption selectedOption = request != null && request.deliveryOption() != null
                ? request.deliveryOption()
                : DeliveryOption.STANDARD;

        if (cart == null || cart.getItems().isEmpty()) {
            return new CheckoutSummaryDto(
                    false,
                    List.of("Your shopping cart is empty"),
                    0,
                    BigDecimal.ZERO.setScale(2),
                    BigDecimal.ZERO.setScale(2),
                    BigDecimal.ZERO.setScale(2),
                    null,
                    null,
                    BigDecimal.ZERO.setScale(2),
                    null,
                    selectedOption,
                    BigDecimal.ZERO.setScale(2),
                    settings.gstRatePercent(),
                    BigDecimal.ZERO.setScale(2),
                    BigDecimal.ZERO.setScale(2),
                    buildDeliveryOptions(BigDecimal.ZERO, settings),
                    paymentService.isLiveGatewayConfigured(),
                    paymentService.isSimulatedPaymentsEnabled(),
                    paymentService.getAvailablePaymentMethods()
            );
        }

        if (request != null && request.addressId() != null) {
            addressRepository.findByIdAndUserId(request.addressId(), userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Selected delivery address not found"));
        }

        PricingComputation pricing = computePricing(cart, userId, request != null ? request.couponCode() : null);

        boolean ready = pricing.stockIssues().isEmpty() && pricing.totalItemsCount() > 0;
        BigDecimal shippingFee = storePricingSettingsService.calculateShippingFee(
                selectedOption, pricing.discountedSubtotal(), settings);
        BigDecimal taxAmount = storePricingSettingsService.calculateGstAmount(
                pricing.discountedSubtotal(), settings.gstRatePercent());
        BigDecimal grandTotal = pricing.discountedSubtotal().add(shippingFee).add(taxAmount).setScale(2, RoundingMode.HALF_UP);

        return new CheckoutSummaryDto(
                ready,
                pricing.stockIssues(),
                pricing.totalItemsCount(),
                pricing.mrpTotal(),
                pricing.productSavings(),
                pricing.subtotal(),
                pricing.appliedCouponCode(),
                pricing.appliedCouponTitle(),
                pricing.couponDiscount(),
                pricing.couponNotice(),
                selectedOption,
                shippingFee,
                settings.gstRatePercent(),
                taxAmount,
                grandTotal,
                buildDeliveryOptions(pricing.discountedSubtotal(), settings),
                paymentService.isLiveGatewayConfigured(),
                paymentService.isSimulatedPaymentsEnabled(),
                paymentService.getAvailablePaymentMethods()
        );
    }

    @Transactional
    public PlaceOrderOutcome placeOrder(Long userId, PlaceOrderRequest request) {
        String normalizedKey = request.idempotencyKey().trim();
        var existingOrderOpt = orderRepository.findByUserIdAndIdempotencyKey(userId, normalizedKey);
        if (existingOrderOpt.isPresent()) {
            Order existing = existingOrderOpt.get();
            return new PlaceOrderOutcome(
                    orderService.getOrderDetail(userId, existing.getOrderReference()),
                    true
            );
        }

        Cart cart = cartRepository.findWithItemsByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Your shopping cart is empty"));
        if (cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Your shopping cart is empty");
        }

        paymentService.assertPaymentMethodAllowed(request.paymentMethod());

        Address address = addressRepository.findByIdAndUserId(request.addressId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Selected delivery address not found"));

        PricingComputation pricing = computePricing(cart, userId, request.couponCode());
        if (!pricing.stockIssues().isEmpty()) {
            throw new ConflictException(String.join("; ", pricing.stockIssues()));
        }

        String orderRef = generateOrderReference();

        // Reserve stock in deterministic product-ID order to avoid row lock deadlocks
        List<CartItem> sortedItems = cart.getItems().stream()
                .sorted(Comparator.comparing(item -> item.getProduct().getId()))
                .toList();

        for (CartItem item : sortedItems) {
            Product product = item.getProduct();
            ProductVariant variant = item.getVariant();
            if (variant != null && variant.getStockQuantity() < item.getQuantity()) {
                throw new ConflictException("Insufficient variant stock for " + product.getName());
            }
            inventoryService.reserveStock(product.getId(), item.getQuantity(), "ORDER", orderRef, userId);
        }

        PricingSettings settings = storePricingSettingsService.getPricingSettings();
        BigDecimal shippingFee = storePricingSettingsService.calculateShippingFee(
                request.deliveryOption(), pricing.discountedSubtotal(), settings);
        BigDecimal taxAmount = storePricingSettingsService.calculateGstAmount(
                pricing.discountedSubtotal(), settings.gstRatePercent());
        BigDecimal grandTotal = pricing.discountedSubtotal().add(shippingFee).add(taxAmount).setScale(2, RoundingMode.HALF_UP);

        Order order = new Order();
        order.setOrderReference(orderRef);
        order.setUser(cart.getUser());
        order.setIdempotencyKey(normalizedKey);
        order.setStatus(OrderStatus.PENDING);
        order.setDeliveryOption(request.deliveryOption());
        order.setPaymentMethod(request.paymentMethod().name());
        order.setCouponCode(pricing.appliedCouponCode());
        order.setMrpTotal(pricing.mrpTotal());
        order.setProductSavings(pricing.productSavings());
        order.setSubtotal(pricing.subtotal());
        order.setCouponDiscount(pricing.couponDiscount());
        order.setShippingFee(shippingFee);
        order.setTaxAmount(taxAmount);
        order.setTaxRatePercent(settings.gstRatePercent());
        order.setGrandTotal(grandTotal);

        order.setShippingFullName(address.getFullName());
        order.setShippingPhone(address.getPhone());
        order.setShippingAddressLine1(address.getAddressLine1());
        order.setShippingAddressLine2(address.getAddressLine2());
        order.setShippingLandmark(address.getLandmark());
        order.setShippingCity(address.getCity());
        order.setShippingState(address.getState());
        order.setShippingPostalCode(address.getPostalCode());
        order.setShippingCountry(address.getCountry());
        order.setShippingAddressType(address.getAddressType());

        for (CartItem cartItem : cart.getItems()) {
            Product p = cartItem.getProduct();
            ProductVariant variant = cartItem.getVariant();
            BigDecimal unitPrice = resolveUnitPrice(p, variant);
            BigDecimal originalUnitPrice = p.getOriginalPrice() != null ? p.getOriginalPrice().max(unitPrice) : unitPrice;
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(cartItem.getQuantity())).setScale(2, RoundingMode.HALF_UP);

            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProduct(p);
            oi.setVariant(variant);
            oi.setSku(variant != null ? variant.getVariantSku() : p.getSku());
            oi.setProductName(p.getName());
            oi.setProductSlug(p.getSlug());
            oi.setBrandName(p.getBrand().getName());
            oi.setVariantLabel(formatVariantLabel(variant));
            oi.setPrimaryImageUrl(p.getPrimaryImageUrl());
            oi.setUnitPrice(unitPrice.setScale(2, RoundingMode.HALF_UP));
            oi.setOriginalUnitPrice(originalUnitPrice.setScale(2, RoundingMode.HALF_UP));
            oi.setQuantity(cartItem.getQuantity());
            oi.setLineTotal(lineTotal);
            order.getItems().add(oi);
        }

        Order savedOrder = orderRepository.save(order);

        Payment payment = paymentService.initiatePayment(
                savedOrder,
                request.paymentMethod(),
                request.simulateOutcome(),
                request.sandboxVpa(),
                request.cardLast4Label()
        );

        boolean awaitOnlineConfirmation = request.paymentMethod() != PaymentMethod.COD
                && payment.getStatus() == PaymentStatus.PENDING;
        savedOrder.setStatus(awaitOnlineConfirmation ? OrderStatus.PENDING : OrderStatus.CONFIRMED);
        savedOrder = orderRepository.save(savedOrder);

        Shipment shipment = new Shipment();
        shipment.setOrder(savedOrder);
        shipment.setDeliveryOption(request.deliveryOption());
        shipment.setCarrierName(resolveCarrier(request.deliveryOption()));
        shipment.setTrackingNumber("SHPZ-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase());
        shipment.setStatus(ShipmentStatus.LABEL_CREATED);
        shipment.setEstimatedDeliveryDate(LocalDate.now().plusDays(request.deliveryOption().getEstimatedDays()));
        shipment.setTrackingNotes(awaitOnlineConfirmation
                ? "Shipment label generated; awaiting simulated payment confirmation"
                : "Order confirmed and queued for fulfillment");
        Shipment savedShipment = shipmentRepository.save(shipment);

        if (pricing.appliedCoupon() != null && pricing.couponDiscount().compareTo(BigDecimal.ZERO) > 0) {
            couponService.recordUsage(pricing.appliedCoupon(), cart.getUser(), pricing.couponDiscount(), orderRef);
        }

        cart.getItems().clear();
        cart.setAppliedCoupon(null);
        cartRepository.save(cart);

        return new PlaceOrderOutcome(
                orderMapper.toDetailDto(savedOrder, payment, savedShipment, null, List.of()),
                false
        );
    }

    private PricingComputation computePricing(Cart cart, Long userId, String explicitCouponCode) {
        List<String> stockIssues = new ArrayList<>();
        List<CartLineBasis> basis = new ArrayList<>();
        BigDecimal mrpTotal = BigDecimal.ZERO;
        BigDecimal subtotal = BigDecimal.ZERO;
        int totalItemsCount = 0;

        for (CartItem item : cart.getItems()) {
            Product p = item.getProduct();
            ProductVariant variant = item.getVariant();
            if (!Boolean.TRUE.equals(p.getActive())) {
                stockIssues.add(p.getName() + " is no longer available");
            }
            InventoryDto inv = inventoryService.getInventoryByProductId(p.getId());
            int available = variant != null ? Math.min(inv.availableStock(), variant.getStockQuantity()) : inv.availableStock();
            if (available < item.getQuantity()) {
                stockIssues.add("Only " + available + " unit(s) available for " + p.getName());
            }

            BigDecimal unitPrice = resolveUnitPrice(p, variant);
            BigDecimal origPrice = p.getOriginalPrice() != null ? p.getOriginalPrice().max(unitPrice) : unitPrice;
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(item.getQuantity())).setScale(2, RoundingMode.HALF_UP);
            BigDecimal lineMrp = origPrice.multiply(BigDecimal.valueOf(item.getQuantity())).setScale(2, RoundingMode.HALF_UP);

            mrpTotal = mrpTotal.add(lineMrp);
            subtotal = subtotal.add(lineTotal);
            totalItemsCount += item.getQuantity();

            Category cat = p.getCategory();
            Long parentId = cat.getParent() != null ? cat.getParent().getId() : null;
            basis.add(new CartLineBasis(p.getId(), cat.getId(), parentId, lineTotal));
        }

        BigDecimal productSavings = mrpTotal.subtract(subtotal).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

        String candidateCode = (explicitCouponCode != null && !explicitCouponCode.isBlank())
                ? explicitCouponCode.trim()
                : (cart.getAppliedCoupon() != null ? cart.getAppliedCoupon().getCode() : null);

        Coupon appliedCoupon = null;
        String appliedCode = null;
        String appliedTitle = null;
        BigDecimal couponDiscount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        String couponNotice = null;

        if (candidateCode != null) {
            CouponService.CouponCheckOutcome outcome = couponService.checkCoupon(userId, candidateCode, basis);
            if (outcome.valid()) {
                CouponEvaluationResult res = outcome.result();
                appliedCoupon = res.coupon();
                appliedCode = res.code();
                appliedTitle = res.title();
                couponDiscount = res.discountAmount();
            } else if (explicitCouponCode != null && !explicitCouponCode.isBlank()) {
                throw new IllegalArgumentException(outcome.errorMessage());
            } else {
                couponNotice = "Coupon " + candidateCode + " could not be applied: " + outcome.errorMessage();
            }
        }

        BigDecimal discountedSubtotal = subtotal.subtract(couponDiscount).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

        return new PricingComputation(
                stockIssues,
                totalItemsCount,
                mrpTotal.setScale(2, RoundingMode.HALF_UP),
                productSavings,
                subtotal.setScale(2, RoundingMode.HALF_UP),
                appliedCoupon,
                appliedCode,
                appliedTitle,
                couponDiscount,
                couponNotice,
                discountedSubtotal
        );
    }

    private List<DeliveryOptionDto> buildDeliveryOptions(BigDecimal discountedSubtotal, PricingSettings settings) {
        List<DeliveryOptionDto> options = new ArrayList<>();
        for (DeliveryOption opt : DeliveryOption.values()) {
            options.add(new DeliveryOptionDto(
                    opt.name(),
                    opt.getLabel(),
                    opt.getEstimatedDays(),
                    storePricingSettingsService.calculateShippingFee(opt, discountedSubtotal, settings),
                    LocalDate.now().plusDays(opt.getEstimatedDays()).toString()
            ));
        }
        return options;
    }

    private BigDecimal resolveUnitPrice(Product product, ProductVariant variant) {
        if (variant != null && variant.getPriceOverride() != null) {
            return variant.getPriceOverride();
        }
        return product.getPrice();
    }

    private String formatVariantLabel(ProductVariant variant) {
        if (variant == null) {
            return null;
        }
        List<String> parts = new ArrayList<>();
        if (variant.getColor() != null && !variant.getColor().isBlank()) parts.add(variant.getColor());
        if (variant.getSize() != null && !variant.getSize().isBlank()) parts.add(variant.getSize());
        return parts.isEmpty() ? variant.getVariantSku() : String.join(" · ", parts);
    }

    private String resolveCarrier(DeliveryOption option) {
        return switch (option) {
            case STANDARD -> "SHOPZY Surface Express";
            case EXPRESS -> "BlueDart Air Priority";
            case SAME_DAY -> "SHOPZY HyperLocal Courier";
        };
    }

    private String generateOrderReference() {
        String datePart = LocalDate.now().format(ORDER_DATE_FMT);
        String randomPart = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        return "SHP-" + datePart + "-" + randomPart;
    }

    private record PricingComputation(
            List<String> stockIssues,
            int totalItemsCount,
            BigDecimal mrpTotal,
            BigDecimal productSavings,
            BigDecimal subtotal,
            Coupon appliedCoupon,
            String appliedCouponCode,
            String appliedCouponTitle,
            BigDecimal couponDiscount,
            String couponNotice,
            BigDecimal discountedSubtotal
    ) {
    }
}
