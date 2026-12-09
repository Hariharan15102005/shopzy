package com.shopzy.admin.dto;

import com.shopzy.inventory.dto.InventoryDto;
import com.shopzy.order.dto.OrderSummaryDto;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public final class AdminDtos {

    private AdminDtos() {}

    public record RevenuePointDto(String date, BigDecimal revenue, long orderCount) {}

    public record CategoryPerformanceDto(
            Long categoryId,
            String categoryName,
            String categorySlug,
            long unitsSold,
            long orderCount,
            BigDecimal revenue
    ) {}

    public record BestSellerDto(
            Long id,
            String sku,
            String name,
            String slug,
            String categoryName,
            BigDecimal price,
            int soldCount,
            int stockQuantity,
            BigDecimal ratingAverage
    ) {}

    public record AdminDashboardDto(
            BigDecimal totalRevenue,
            long totalOrders,
            long totalCustomers,
            long totalProducts,
            long pendingOrders,
            long lowStockCount,
            List<InventoryDto> lowStockProducts,
            List<BestSellerDto> bestSellingProducts,
            List<OrderSummaryDto> recentOrders,
            List<RevenuePointDto> revenueSeries,
            List<CategoryPerformanceDto> categoryPerformance
    ) {}

    public record SalesAnalyticsDto(
            BigDecimal grossRevenue,
            BigDecimal totalTaxCollected,
            BigDecimal totalCouponDiscounts,
            BigDecimal averageOrderValue,
            long totalOrders,
            Map<String, Long> ordersByStatus,
            Map<String, Long> ordersByPaymentMethod,
            List<RevenuePointDto> dailyRevenue,
            List<CategoryPerformanceDto> categoryPerformance,
            List<BestSellerDto> topProducts
    ) {}

    public record AdminReportSummaryDto(
            Instant generatedAt,
            BigDecimal totalRevenue,
            BigDecimal totalTax,
            BigDecimal totalRefunds,
            long totalOrders,
            long completedOrders,
            long cancelledOrRefundedOrders,
            long totalInventoryUnits,
            BigDecimal inventoryValuation,
            long lowStockItemsCount,
            long totalCouponRedemptions
    ) {}

    public record AdminProductDto(
            Long id,
            String sku,
            String name,
            String slug,
            Long brandId,
            String brandName,
            Long categoryId,
            String categoryName,
            String shortDescription,
            String description,
            BigDecimal price,
            BigDecimal originalPrice,
            int discountPercent,
            int stockQuantity,
            int soldCount,
            BigDecimal ratingAverage,
            int reviewCount,
            boolean featured,
            boolean dealOfDay,
            boolean trending,
            boolean newArrival,
            String badgeLabel,
            String warrantyInfo,
            String returnPolicy,
            String primaryImageUrl,
            boolean active,
            Instant updatedAt
    ) {}

    public record AdminCategoryDto(
            Long id,
            Long parentId,
            String parentName,
            String name,
            String slug,
            String description,
            String imageUrl,
            String iconName,
            int displayOrder,
            boolean active,
            long productCount
    ) {}

    public record AdminBrandDto(
            Long id,
            String name,
            String slug,
            String tagline,
            String logoUrl,
            boolean active,
            long productCount
    ) {}

    public record AdminCustomerDto(
            Long id,
            String fullName,
            String email,
            String phone,
            boolean enabled,
            boolean accountLocked,
            boolean emailVerified,
            List<String> roles,
            long orderCount,
            Instant lastLoginAt,
            Instant createdAt
    ) {}

    public record AdminReviewDto(
            Long id,
            Long productId,
            String productName,
            String productSlug,
            String reviewerName,
            int rating,
            String title,
            String comment,
            boolean verifiedPurchase,
            String moderationStatus,
            String moderationNotes,
            Instant createdAt
    ) {}

    public record PromotionDto(
            Long id,
            String name,
            String code,
            String bannerTitle,
            String description,
            int discountPercent,
            Long targetCategoryId,
            String targetCategoryName,
            Instant startsAt,
            Instant expiresAt,
            boolean active
    ) {}

    public record AdminReturnDto(
            Long id,
            String returnReference,
            String orderReference,
            String customerEmail,
            String reason,
            String comments,
            String status,
            Instant requestedAt,
            Instant resolvedAt
    ) {}

    public record AdminRefundDto(
            Long id,
            String refundReference,
            String orderReference,
            String customerEmail,
            BigDecimal amount,
            String status,
            String reason,
            Instant initiatedAt,
            Instant processedAt
    ) {}

    public record StoreSettingDto(
            Long id,
            String settingKey,
            String settingValue,
            String category,
            String description,
            Instant updatedAt
    ) {}
}
