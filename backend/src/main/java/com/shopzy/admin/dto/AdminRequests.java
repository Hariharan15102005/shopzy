package com.shopzy.admin.dto;

import com.shopzy.review.entity.ReviewModerationStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class AdminRequests {

    private AdminRequests() {}

    public record ProductUpsertRequest(
            @NotBlank @Size(max = 64) String sku,
            @NotBlank @Size(max = 220) String name,
            @NotBlank @Size(max = 240) String slug,
            @NotNull Long brandId,
            @NotNull Long categoryId,
            @NotBlank @Size(max = 500) String shortDescription,
            @NotBlank String description,
            @NotNull @DecimalMin("0.01") BigDecimal price,
            @NotNull @DecimalMin("0.01") BigDecimal originalPrice,
            @Min(0) Integer stockQuantity,
            Boolean featured,
            Boolean dealOfDay,
            Boolean trending,
            Boolean newArrival,
            @Size(max = 50) String badgeLabel,
            @Size(max = 255) String warrantyInfo,
            @Size(max = 255) String returnPolicy,
            @NotBlank @Size(max = 500) String primaryImageUrl,
            Boolean active
    ) {}

    public record CategoryUpsertRequest(
            Long parentId,
            @NotBlank @Size(max = 120) String name,
            @NotBlank @Size(max = 140) String slug,
            @Size(max = 500) String description,
            @Size(max = 500) String imageUrl,
            @Size(max = 50) String iconName,
            Integer displayOrder,
            Boolean active
    ) {}

    public record BrandUpsertRequest(
            @NotBlank @Size(max = 120) String name,
            @NotBlank @Size(max = 140) String slug,
            @Size(max = 255) String tagline,
            @Size(max = 500) String logoUrl,
            Boolean active
    ) {}

    public record CustomerStatusRequest(
            @NotNull Boolean enabled,
            @NotNull Boolean accountLocked
    ) {}

    public record CustomerRolesRequest(
            @NotEmpty List<String> roles
    ) {}

    public record ModerateReviewRequest(
            @NotNull ReviewModerationStatus status,
            @Size(max = 255) String moderationNotes
    ) {}

    public record PromotionUpsertRequest(
            @NotBlank @Size(max = 140) String name,
            @NotBlank @Size(max = 50) String code,
            @NotBlank @Size(max = 180) String bannerTitle,
            @Size(max = 500) String description,
            @NotNull @Min(1) @Max(90) Integer discountPercent,
            Long targetCategoryId,
            Instant startsAt,
            Instant expiresAt,
            Boolean active
    ) {}

    public record ProcessReturnRequest(
            @NotBlank String status,
            @Size(max = 255) String notes
    ) {}

    public record SettingUpdateItem(
            @NotBlank String settingKey,
            @NotBlank @Size(max = 500) String settingValue
    ) {}

    public record UpdateSettingsRequest(
            @NotEmpty List<SettingUpdateItem> settings
    ) {}
}
