package com.shopzy.admin.service;

import com.shopzy.admin.dto.AdminDtos.AdminCustomerDto;
import com.shopzy.admin.dto.AdminDtos.AdminRefundDto;
import com.shopzy.admin.dto.AdminDtos.AdminReturnDto;
import com.shopzy.admin.dto.AdminDtos.AdminReviewDto;
import com.shopzy.admin.dto.AdminDtos.PromotionDto;
import com.shopzy.admin.dto.AdminDtos.StoreSettingDto;
import com.shopzy.admin.dto.AdminRequests.CustomerRolesRequest;
import com.shopzy.admin.dto.AdminRequests.CustomerStatusRequest;
import com.shopzy.admin.dto.AdminRequests.ModerateReviewRequest;
import com.shopzy.admin.dto.AdminRequests.ProcessReturnRequest;
import com.shopzy.admin.dto.AdminRequests.PromotionUpsertRequest;
import com.shopzy.admin.dto.AdminRequests.SettingUpdateItem;
import com.shopzy.admin.dto.AdminRequests.UpdateSettingsRequest;
import com.shopzy.admin.entity.Promotion;
import com.shopzy.admin.entity.StoreSetting;
import com.shopzy.admin.repository.PromotionRepository;
import com.shopzy.admin.repository.StoreSettingRepository;
import com.shopzy.auth.entity.Role;
import com.shopzy.auth.repository.RefreshTokenRepository;
import com.shopzy.auth.repository.RoleRepository;
import com.shopzy.category.entity.Category;
import com.shopzy.category.repository.CategoryRepository;
import com.shopzy.common.dto.PagedResponse;
import com.shopzy.exception.ConflictException;
import com.shopzy.exception.ResourceNotFoundException;
import com.shopzy.order.dto.UpdateOrderStatusRequest;
import com.shopzy.order.entity.Order;
import com.shopzy.order.entity.OrderStatus;
import com.shopzy.order.entity.ReturnRequest;
import com.shopzy.order.entity.ReturnStatus;
import com.shopzy.order.repository.OrderRepository;
import com.shopzy.order.repository.ReturnRequestRepository;
import com.shopzy.order.service.OrderService;
import com.shopzy.payment.entity.Refund;
import com.shopzy.payment.repository.RefundRepository;
import com.shopzy.review.entity.ProductReview;
import com.shopzy.review.entity.ReviewModerationStatus;
import com.shopzy.review.repository.ProductReviewRepository;
import com.shopzy.security.ShopzyUserDetails;
import com.shopzy.user.entity.User;
import com.shopzy.user.repository.UserRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminManagementService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final OrderRepository orderRepository;
    private final OrderService orderService;
    private final ProductReviewRepository reviewRepository;
    private final PromotionRepository promotionRepository;
    private final CategoryRepository categoryRepository;
    private final ReturnRequestRepository returnRequestRepository;
    private final RefundRepository refundRepository;
    private final StoreSettingRepository storeSettingRepository;
    private final AuditLogService auditLogService;

    public AdminManagementService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            RefreshTokenRepository refreshTokenRepository,
            OrderRepository orderRepository,
            OrderService orderService,
            ProductReviewRepository reviewRepository,
            PromotionRepository promotionRepository,
            CategoryRepository categoryRepository,
            ReturnRequestRepository returnRequestRepository,
            RefundRepository refundRepository,
            StoreSettingRepository storeSettingRepository,
            AuditLogService auditLogService
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.orderRepository = orderRepository;
        this.orderService = orderService;
        this.reviewRepository = reviewRepository;
        this.promotionRepository = promotionRepository;
        this.categoryRepository = categoryRepository;
        this.returnRequestRepository = returnRequestRepository;
        this.refundRepository = refundRepository;
        this.storeSettingRepository = storeSettingRepository;
        this.auditLogService = auditLogService;
    }

    // --- CUSTOMERS ---

    @Transactional(readOnly = true)
    public PagedResponse<AdminCustomerDto> listCustomers(String q, int page, int size) {
        Page<User> usersPage = userRepository
                .searchForAdmin(q, PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 50)));
        List<Long> userIds = usersPage.getContent().stream().map(User::getId).toList();
        Map<Long, Long> orderCounts = new HashMap<>();
        if (!userIds.isEmpty()) {
            for (Object[] row : orderRepository.countOrdersByUserIds(userIds)) {
                orderCounts.put((Long) row[0], ((Number) row[1]).longValue());
            }
        }
        Page<AdminCustomerDto> res = usersPage.map(u -> toCustomerDto(u, orderCounts.getOrDefault(u.getId(), 0L)));
        return PagedResponse.from(res);
    }

    @Transactional
    public AdminCustomerDto updateCustomerStatus(
            Long userId,
            CustomerStatusRequest req,
            ShopzyUserDetails actor
    ) {
        if (userId.equals(actor.getUserId()) && (!req.enabled() || req.accountLocked())) {
            throw new ConflictException("Administrators cannot disable or lock their own active account");
        }
        User user = userRepository.findWithRolesById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found"));
        user.setEnabled(req.enabled());
        user.setAccountLocked(req.accountLocked());
        User saved = userRepository.save(user);
        if (!req.enabled() || req.accountLocked()) {
            refreshTokenRepository.revokeAllActiveByUserId(userId);
        }
        auditLogService.record(actor, "CUSTOMER_STATUS_UPDATED", "USER", String.valueOf(userId),
                "enabled=" + req.enabled() + ", locked=" + req.accountLocked());
        return toCustomerDto(saved);
    }

    @Transactional
    public AdminCustomerDto updateCustomerRoles(
            Long userId,
            CustomerRolesRequest req,
            ShopzyUserDetails actor
    ) {
        User user = userRepository.findWithRolesById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found"));
        Set<Role> nextRoles = new HashSet<>();
        for (String roleName : req.roles()) {
            Role role = roleRepository.findByName(roleName.trim().toUpperCase())
                    .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));
            nextRoles.add(role);
        }
        if (userId.equals(actor.getUserId())
                && nextRoles.stream().noneMatch(r -> "ROLE_ADMIN".equals(r.getName()))) {
            throw new ConflictException("Administrators cannot remove ROLE_ADMIN from their own account");
        }
        user.getRoles().clear();
        user.getRoles().addAll(nextRoles);
        User saved = userRepository.save(user);
        auditLogService.record(actor, "CUSTOMER_ROLES_UPDATED", "USER", String.valueOf(userId),
                "roles=" + nextRoles.stream().map(Role::getName).sorted().toList());
        return toCustomerDto(saved);
    }

    // --- REVIEWS ---

    @Transactional(readOnly = true)
    public PagedResponse<AdminReviewDto> listReviews(ReviewModerationStatus status, String q, int page, int size) {
        Page<AdminReviewDto> res = reviewRepository
                .searchForAdmin(status, q, PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 50)))
                .map(this::toReviewDto);
        return PagedResponse.from(res);
    }

    @Transactional
    public AdminReviewDto moderateReview(Long reviewId, ModerateReviewRequest req, ShopzyUserDetails actor) {
        ProductReview review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        review.setModerationStatus(req.status());
        review.setModerationNotes(req.moderationNotes() != null ? req.moderationNotes().trim() : null);
        review.setModeratedBy(actor.getUserId());
        review.setModeratedAt(Instant.now());
        ProductReview saved = reviewRepository.save(review);

        auditLogService.record(actor, "REVIEW_MODERATED", "REVIEW", String.valueOf(reviewId),
                "status=" + req.status());
        return toReviewDto(saved);
    }

    // --- PROMOTIONS ---

    @Transactional(readOnly = true)
    public List<PromotionDto> listPromotions() {
        return promotionRepository.findAllByOrderByCreatedAtDescIdDesc()
                .stream()
                .map(this::toPromotionDto)
                .toList();
    }

    @Transactional
    public PromotionDto createPromotion(PromotionUpsertRequest req, ShopzyUserDetails actor) {
        String code = req.code().trim().toUpperCase();
        if (promotionRepository.existsByCodeIgnoreCase(code)) {
            throw new ConflictException("Promotion code already exists: " + code);
        }
        Promotion promo = new Promotion();
        applyPromotionFields(promo, req, code);
        Promotion saved = promotionRepository.save(promo);
        auditLogService.record(actor, "PROMOTION_CREATED", "PROMOTION", String.valueOf(saved.getId()),
                "code=" + saved.getCode());
        return toPromotionDto(saved);
    }

    @Transactional
    public PromotionDto updatePromotion(Long id, PromotionUpsertRequest req, ShopzyUserDetails actor) {
        Promotion promo = promotionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Promotion not found"));
        String code = req.code().trim().toUpperCase();
        if (!promo.getCode().equalsIgnoreCase(code) && promotionRepository.existsByCodeIgnoreCase(code)) {
            throw new ConflictException("Promotion code already exists: " + code);
        }
        applyPromotionFields(promo, req, code);
        Promotion saved = promotionRepository.save(promo);
        auditLogService.record(actor, "PROMOTION_UPDATED", "PROMOTION", String.valueOf(saved.getId()),
                "code=" + saved.getCode());
        return toPromotionDto(saved);
    }

    @Transactional
    public PromotionDto togglePromotion(Long id, ShopzyUserDetails actor) {
        Promotion promo = promotionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Promotion not found"));
        promo.setActive(!Boolean.TRUE.equals(promo.getActive()));
        Promotion saved = promotionRepository.save(promo);
        auditLogService.record(actor, "PROMOTION_TOGGLED", "PROMOTION", String.valueOf(id),
                "active=" + saved.getActive());
        return toPromotionDto(saved);
    }

    // --- RETURNS & REFUNDS ---

    @Transactional(readOnly = true)
    public PagedResponse<AdminReturnDto> listReturns(ReturnStatus status, int page, int size) {
        PageRequest pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 50));
        Page<AdminReturnDto> res = (status != null
                ? returnRequestRepository.findByStatusOrderByRequestedAtDescIdDesc(status, pageable)
                : returnRequestRepository.findAllByOrderByRequestedAtDescIdDesc(pageable))
                .map(this::toReturnDto);
        return PagedResponse.from(res);
    }

    @Transactional
    public AdminReturnDto processReturn(String returnReference, ProcessReturnRequest req, ShopzyUserDetails actor) {
        ReturnRequest rr = returnRequestRepository.findByReturnReference(returnReference)
                .orElseThrow(() -> new ResourceNotFoundException("Return request not found: " + returnReference));

        ReturnStatus targetStatus = ReturnStatus.valueOf(req.status().trim().toUpperCase());
        Order order = rr.getOrder();

        if (targetStatus == ReturnStatus.COMPLETED) {
            if (order.getStatus() == OrderStatus.RETURN_REQUESTED) {
                orderService.transitionOrderStatus(
                        order.getOrderReference(),
                        new UpdateOrderStatusRequest(OrderStatus.RETURNED, req.notes()),
                        actor.getUserId()
                );
            }
            rr.setStatus(ReturnStatus.COMPLETED);
            rr.setResolvedAt(Instant.now());
        } else if (targetStatus == ReturnStatus.REJECTED) {
            if (order.getStatus() == OrderStatus.RETURN_REQUESTED) {
                orderService.transitionOrderStatus(
                        order.getOrderReference(),
                        new UpdateOrderStatusRequest(OrderStatus.DELIVERED, req.notes()),
                        actor.getUserId()
                );
            }
            rr.setStatus(ReturnStatus.REJECTED);
            rr.setResolvedAt(Instant.now());
        } else {
            rr.setStatus(targetStatus);
        }

        ReturnRequest saved = returnRequestRepository.save(rr);
        auditLogService.record(actor, "RETURN_PROCESSED", "RETURN", returnReference,
                "status=" + saved.getStatus());
        return toReturnDto(saved);
    }

    @Transactional(readOnly = true)
    public PagedResponse<AdminRefundDto> listRefunds(int page, int size) {
        Page<AdminRefundDto> res = refundRepository
                .findAllByOrderByInitiatedAtDescIdDesc(PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 50)))
                .map(this::toRefundDto);
        return PagedResponse.from(res);
    }

    @Transactional
    public void issueRefundForOrder(String orderReference, String notes, ShopzyUserDetails actor) {
        orderService.transitionOrderStatus(
                orderReference,
                new UpdateOrderStatusRequest(OrderStatus.REFUNDED, notes),
                actor.getUserId()
        );
        auditLogService.record(actor, "REFUND_ISSUED", "ORDER", orderReference,
                notes != null ? notes : "Refund processed by admin");
    }

    // --- STORE SETTINGS ---

    @Transactional(readOnly = true)
    public List<StoreSettingDto> listSettings() {
        return storeSettingRepository.findAllByOrderByCategoryAscSettingKeyAsc()
                .stream()
                .map(this::toSettingDto)
                .toList();
    }

    @Transactional
    public List<StoreSettingDto> updateSettings(UpdateSettingsRequest req, ShopzyUserDetails actor) {
        for (SettingUpdateItem item : req.settings()) {
            String key = item.settingKey().trim();
            String value = item.settingValue().trim();
            validateSettingValue(key, value);
            StoreSetting setting = storeSettingRepository.findBySettingKey(key)
                    .orElseThrow(() -> new ResourceNotFoundException("Setting not found: " + item.settingKey()));
            setting.setSettingValue(value);
            setting.setUpdatedBy(actor.getUserId());
            storeSettingRepository.save(setting);
        }
        auditLogService.record(actor, "SETTINGS_UPDATED", "STORE_SETTING", "BATCH",
                "Updated " + req.settings().size() + " setting(s)");
        return listSettings();
    }

    private void validateSettingValue(String key, String value) {
        if (StorePricingSettingsService.KEY_FREE_SHIPPING_THRESHOLD.equals(key)
                || StorePricingSettingsService.KEY_STANDARD_SHIPPING_FEE.equals(key)) {
            BigDecimal parsed;
            try {
                parsed = new BigDecimal(value);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException(key + " must be a valid non-negative decimal number");
            }
            if (parsed.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(key + " must be zero or greater");
            }
        } else if (StorePricingSettingsService.KEY_GST_RATE_PERCENT.equals(key)) {
            BigDecimal parsed;
            try {
                parsed = new BigDecimal(value);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException(key + " must be a valid percentage between 0 and 100");
            }
            if (parsed.compareTo(BigDecimal.ZERO) < 0 || parsed.compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException(key + " must be between 0 and 100");
            }
        }
    }

    private void applyPromotionFields(Promotion promo, PromotionUpsertRequest req, String code) {
        Category cat = null;
        if (req.targetCategoryId() != null) {
            cat = categoryRepository.findById(req.targetCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Target category not found"));
        }
        promo.setName(req.name().trim());
        promo.setCode(code);
        promo.setBannerTitle(req.bannerTitle().trim());
        promo.setDescription(req.description() != null ? req.description().trim() : null);
        promo.setDiscountPercent(req.discountPercent());
        promo.setTargetCategory(cat);
        promo.setStartsAt(req.startsAt());
        promo.setExpiresAt(req.expiresAt());
        promo.setActive(req.active() == null || req.active());
    }

    private AdminCustomerDto toCustomerDto(User u) {
        return toCustomerDto(u, orderRepository.countByUserId(u.getId()));
    }

    private AdminCustomerDto toCustomerDto(User u, long orderCount) {
        List<String> roles = u.getRoles().stream().map(Role::getName).sorted().toList();
        return new AdminCustomerDto(
                u.getId(), u.getFullName(), u.getEmail(), u.getPhone(),
                Boolean.TRUE.equals(u.getEnabled()), Boolean.TRUE.equals(u.getAccountLocked()),
                Boolean.TRUE.equals(u.getEmailVerified()), roles,
                orderCount, u.getLastLoginAt(), u.getCreatedAt()
        );
    }

    private AdminReviewDto toReviewDto(ProductReview r) {
        return new AdminReviewDto(
                r.getId(), r.getProduct().getId(), r.getProduct().getName(), r.getProduct().getSlug(),
                r.getReviewerName(), r.getRating(), r.getTitle(), r.getComment(),
                Boolean.TRUE.equals(r.getVerifiedPurchase()), r.getModerationStatus().name(),
                r.getModerationNotes(), r.getCreatedAt()
        );
    }

    private PromotionDto toPromotionDto(Promotion p) {
        return new PromotionDto(
                p.getId(), p.getName(), p.getCode(), p.getBannerTitle(), p.getDescription(),
                p.getDiscountPercent(),
                p.getTargetCategory() != null ? p.getTargetCategory().getId() : null,
                p.getTargetCategory() != null ? p.getTargetCategory().getName() : null,
                p.getStartsAt(), p.getExpiresAt(), Boolean.TRUE.equals(p.getActive())
        );
    }

    private AdminReturnDto toReturnDto(ReturnRequest rr) {
        return new AdminReturnDto(
                rr.getId(), rr.getReturnReference(), rr.getOrder().getOrderReference(),
                rr.getUser().getEmail(), rr.getReason(), rr.getComments(),
                rr.getStatus().name(), rr.getRequestedAt(), rr.getResolvedAt()
        );
    }

    private AdminRefundDto toRefundDto(Refund r) {
        return new AdminRefundDto(
                r.getId(), r.getRefundReference(), r.getOrder().getOrderReference(),
                r.getOrder().getUser().getEmail(), r.getAmount(), r.getStatus().name(),
                r.getReason(), r.getInitiatedAt(), r.getProcessedAt()
        );
    }

    private StoreSettingDto toSettingDto(StoreSetting s) {
        return new StoreSettingDto(
                s.getId(), s.getSettingKey(), s.getSettingValue(),
                s.getCategory(), s.getDescription(), s.getUpdatedAt()
        );
    }
}
