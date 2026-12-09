package com.shopzy.coupon.service;

import com.shopzy.category.entity.Category;
import com.shopzy.category.repository.CategoryRepository;
import com.shopzy.coupon.dto.CouponDto;
import com.shopzy.coupon.dto.CouponEvaluationResult;
import com.shopzy.coupon.dto.CreateCouponRequest;
import com.shopzy.coupon.entity.Coupon;
import com.shopzy.coupon.entity.CouponUsage;
import com.shopzy.coupon.entity.DiscountType;
import com.shopzy.coupon.repository.CouponRepository;
import com.shopzy.coupon.repository.CouponUsageRepository;
import com.shopzy.exception.ConflictException;
import com.shopzy.exception.ResourceNotFoundException;
import com.shopzy.order.entity.OrderStatus;
import com.shopzy.order.repository.OrderRepository;
import com.shopzy.user.entity.User;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CouponService {

    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    public record CouponCheckOutcome(
            boolean valid,
            CouponEvaluationResult result,
            String errorMessage,
            boolean notFound
    ) {
    }

    public record CartLineBasis(
            Long productId,
            Long categoryId,
            Long parentCategoryId,
            BigDecimal lineTotal
    ) {
    }

    private final CouponRepository couponRepository;
    private final CouponUsageRepository couponUsageRepository;
    private final CategoryRepository categoryRepository;
    private final OrderRepository orderRepository;

    public CouponService(
            CouponRepository couponRepository,
            CouponUsageRepository couponUsageRepository,
            CategoryRepository categoryRepository,
            OrderRepository orderRepository
    ) {
        this.couponRepository = couponRepository;
        this.couponUsageRepository = couponUsageRepository;
        this.categoryRepository = categoryRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public List<CouponDto> listAvailableCoupons() {
        Instant now = Instant.now();
        return couponRepository.findByActiveTrueOrderByMinPurchaseAmountAscIdAsc()
                .stream()
                .filter(c -> c.getStartsAt() == null || !now.isBefore(c.getStartsAt()))
                .filter(c -> c.getExpiresAt() == null || !now.isAfter(c.getExpiresAt()))
                .filter(c -> c.getUsageLimitTotal() == null || c.getUsedCount() < c.getUsageLimitTotal())
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CouponDto> listAllCoupons() {
        return couponRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional
    public CouponDto createCoupon(CreateCouponRequest request) {
        String normalizedCode = request.code().trim().toUpperCase();
        if (couponRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new ConflictException("Coupon code already exists: " + normalizedCode);
        }
        if (request.discountType() == DiscountType.PERCENTAGE
                && request.discountValue().compareTo(ONE_HUNDRED) > 0) {
            throw new IllegalArgumentException("Percentage discount cannot exceed 100%");
        }

        Category restrictedCategory = null;
        if (request.restrictedCategorySlug() != null && !request.restrictedCategorySlug().isBlank()) {
            restrictedCategory = categoryRepository.findBySlugAndActiveTrue(request.restrictedCategorySlug().trim())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Category not found: " + request.restrictedCategorySlug()));
        }

        Coupon coupon = new Coupon();
        coupon.setCode(normalizedCode);
        coupon.setTitle(request.title().trim());
        coupon.setDescription(request.description() != null ? request.description().trim() : null);
        coupon.setDiscountType(request.discountType());
        coupon.setDiscountValue(request.discountValue().setScale(2, RoundingMode.HALF_UP));
        coupon.setMinPurchaseAmount(request.minPurchaseAmount() != null
                ? request.minPurchaseAmount().setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO);
        coupon.setMaxDiscountAmount(request.maxDiscountAmount() != null
                ? request.maxDiscountAmount().setScale(2, RoundingMode.HALF_UP)
                : null);
        coupon.setStartsAt(request.startsAt());
        coupon.setExpiresAt(request.expiresAt());
        coupon.setUsageLimitTotal(request.usageLimitTotal());
        coupon.setUsageLimitPerUser(request.usageLimitPerUser() != null ? request.usageLimitPerUser() : 1);
        coupon.setFirstOrderOnly(Boolean.TRUE.equals(request.firstOrderOnly()));
        coupon.setRestrictedCategory(restrictedCategory);
        coupon.setActive(request.active() == null || request.active());

        return toDto(couponRepository.save(coupon));
    }

    @Transactional
    public CouponDto updateCoupon(Long couponId, CreateCouponRequest request) {
        Coupon coupon = couponRepository.findById(couponId)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found"));
        String normalizedCode = request.code().trim().toUpperCase();
        if (!coupon.getCode().equalsIgnoreCase(normalizedCode)
                && couponRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new ConflictException("Coupon code already exists: " + normalizedCode);
        }
        if (request.discountType() == DiscountType.PERCENTAGE
                && request.discountValue().compareTo(ONE_HUNDRED) > 0) {
            throw new IllegalArgumentException("Percentage discount cannot exceed 100%");
        }
        Category restrictedCategory = null;
        if (request.restrictedCategorySlug() != null && !request.restrictedCategorySlug().isBlank()) {
            restrictedCategory = categoryRepository.findBySlugAndActiveTrue(request.restrictedCategorySlug().trim())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Category not found: " + request.restrictedCategorySlug()));
        }
        coupon.setCode(normalizedCode);
        coupon.setTitle(request.title().trim());
        coupon.setDescription(request.description() != null ? request.description().trim() : null);
        coupon.setDiscountType(request.discountType());
        coupon.setDiscountValue(request.discountValue().setScale(2, RoundingMode.HALF_UP));
        coupon.setMinPurchaseAmount(request.minPurchaseAmount() != null
                ? request.minPurchaseAmount().setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO);
        coupon.setMaxDiscountAmount(request.maxDiscountAmount() != null
                ? request.maxDiscountAmount().setScale(2, RoundingMode.HALF_UP)
                : null);
        coupon.setStartsAt(request.startsAt());
        coupon.setExpiresAt(request.expiresAt());
        coupon.setUsageLimitTotal(request.usageLimitTotal());
        coupon.setUsageLimitPerUser(request.usageLimitPerUser() != null ? request.usageLimitPerUser() : 1);
        coupon.setFirstOrderOnly(Boolean.TRUE.equals(request.firstOrderOnly()));
        coupon.setRestrictedCategory(restrictedCategory);
        if (request.active() != null) {
            coupon.setActive(request.active());
        }
        return toDto(couponRepository.save(coupon));
    }

    @Transactional
    public CouponDto toggleCouponActive(Long couponId) {
        Coupon coupon = couponRepository.findById(couponId)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found"));
        coupon.setActive(!Boolean.TRUE.equals(coupon.getActive()));
        return toDto(couponRepository.save(coupon));
    }

    @Transactional(readOnly = true)
    public CouponEvaluationResult evaluateCoupon(Long userId, String rawCode, List<CartLineBasis> items) {
        CouponCheckOutcome outcome = checkCoupon(userId, rawCode, items);
        if (!outcome.valid()) {
            if (outcome.notFound()) {
                throw new ResourceNotFoundException(outcome.errorMessage());
            }
            throw new IllegalArgumentException(outcome.errorMessage());
        }
        return outcome.result();
    }

    @Transactional(readOnly = true)
    public CouponCheckOutcome checkCoupon(Long userId, String rawCode, List<CartLineBasis> items) {
        if (rawCode == null || rawCode.isBlank()) {
            return new CouponCheckOutcome(false, null, "Coupon code is required", false);
        }
        if (items == null || items.isEmpty()) {
            return new CouponCheckOutcome(false, null, "Add items to your cart before applying a coupon", false);
        }

        String normalizedCode = rawCode.trim().toUpperCase();
        Coupon coupon = couponRepository.findByCodeIgnoreCase(normalizedCode).orElse(null);
        if (coupon == null) {
            return new CouponCheckOutcome(false, null, "Invalid coupon code: " + normalizedCode, true);
        }

        if (!Boolean.TRUE.equals(coupon.getActive())) {
            return new CouponCheckOutcome(false, null, "Coupon " + normalizedCode + " is currently inactive", false);
        }

        Instant now = Instant.now();
        if (coupon.getStartsAt() != null && now.isBefore(coupon.getStartsAt())) {
            return new CouponCheckOutcome(false, null, "Coupon " + normalizedCode + " is not active yet", false);
        }
        if (coupon.getExpiresAt() != null && now.isAfter(coupon.getExpiresAt())) {
            return new CouponCheckOutcome(false, null, "Coupon " + normalizedCode + " has expired", false);
        }

        if (coupon.getUsageLimitTotal() != null && coupon.getUsedCount() >= coupon.getUsageLimitTotal()) {
            return new CouponCheckOutcome(false, null, "Coupon " + normalizedCode + " has reached its usage limit", false);
        }

        long userUsages = couponUsageRepository.countByCouponIdAndUserId(coupon.getId(), userId);
        if (userUsages >= coupon.getUsageLimitPerUser()) {
            return new CouponCheckOutcome(false, null, "You have already reached the usage limit for coupon " + normalizedCode, false);
        }

        if (Boolean.TRUE.equals(coupon.getFirstOrderOnly())
                && (couponUsageRepository.existsByUserId(userId)
                || orderRepository.existsByUserIdAndStatusNot(userId, OrderStatus.CANCELLED))) {
            return new CouponCheckOutcome(false, null, "Coupon " + normalizedCode + " is valid only on your first order", false);
        }

        BigDecimal eligibleSubtotal;
        Category restricted = coupon.getRestrictedCategory();
        if (restricted != null) {
            Long restrictedId = restricted.getId();
            eligibleSubtotal = items.stream()
                    .filter(item -> restrictedId.equals(item.categoryId())
                            || restrictedId.equals(item.parentCategoryId()))
                    .map(CartLineBasis::lineTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (eligibleSubtotal.compareTo(BigDecimal.ZERO) <= 0) {
                return new CouponCheckOutcome(
                        false,
                        null,
                        "Coupon " + normalizedCode + " applies only to " + restricted.getName() + " products",
                        false
                );
            }
        } else {
            eligibleSubtotal = items.stream()
                    .map(CartLineBasis::lineTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        BigDecimal minPurchase = coupon.getMinPurchaseAmount() != null
                ? coupon.getMinPurchaseAmount()
                : BigDecimal.ZERO;
        if (eligibleSubtotal.compareTo(minPurchase) < 0) {
            return new CouponCheckOutcome(
                    false,
                    null,
                    "Minimum eligible purchase of ₹" + minPurchase.setScale(0, RoundingMode.HALF_UP)
                            + " required for coupon " + normalizedCode,
                    false
            );
        }

        BigDecimal rawDiscount;
        if (coupon.getDiscountType() == DiscountType.PERCENTAGE) {
            rawDiscount = eligibleSubtotal
                    .multiply(coupon.getDiscountValue())
                    .divide(ONE_HUNDRED, 2, RoundingMode.HALF_UP);
        } else {
            rawDiscount = coupon.getDiscountValue().setScale(2, RoundingMode.HALF_UP);
        }

        if (coupon.getMaxDiscountAmount() != null && rawDiscount.compareTo(coupon.getMaxDiscountAmount()) > 0) {
            rawDiscount = coupon.getMaxDiscountAmount().setScale(2, RoundingMode.HALF_UP);
        }
        if (rawDiscount.compareTo(eligibleSubtotal) > 0) {
            rawDiscount = eligibleSubtotal.setScale(2, RoundingMode.HALF_UP);
        }

        CouponEvaluationResult result = new CouponEvaluationResult(
                coupon,
                coupon.getCode(),
                coupon.getTitle(),
                eligibleSubtotal.setScale(2, RoundingMode.HALF_UP),
                rawDiscount.setScale(2, RoundingMode.HALF_UP)
        );
        return new CouponCheckOutcome(true, result, null, false);
    }

    @Transactional
    public void recordUsage(Coupon coupon, User user, BigDecimal discountApplied, String orderReference) {
        coupon.setUsedCount(coupon.getUsedCount() + 1);
        couponRepository.save(coupon);

        CouponUsage usage = new CouponUsage();
        usage.setCoupon(coupon);
        usage.setUser(user);
        usage.setDiscountApplied(discountApplied);
        usage.setOrderReference(orderReference);
        couponUsageRepository.save(usage);
    }

    public CouponDto toDto(Coupon c) {
        Category cat = c.getRestrictedCategory();
        return new CouponDto(
                c.getId(),
                c.getCode(),
                c.getTitle(),
                c.getDescription(),
                c.getDiscountType().name(),
                c.getDiscountValue(),
                c.getMinPurchaseAmount(),
                c.getMaxDiscountAmount(),
                c.getExpiresAt(),
                Boolean.TRUE.equals(c.getFirstOrderOnly()),
                cat != null ? cat.getSlug() : null,
                cat != null ? cat.getName() : null,
                Boolean.TRUE.equals(c.getActive())
        );
    }
}
