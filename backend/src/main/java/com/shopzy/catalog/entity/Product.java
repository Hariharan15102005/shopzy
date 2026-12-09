package com.shopzy.catalog.entity;

import com.shopzy.brand.entity.Brand;
import com.shopzy.category.entity.Category;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String sku;

    @Column(nullable = false, length = 220)
    private String name;

    @Column(nullable = false, unique = true, length = 240)
    private String slug;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "brand_id", nullable = false)
    private Brand brand;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(name = "short_description", nullable = false, length = 500)
    private String shortDescription;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "specifications_json", columnDefinition = "TEXT")
    private String specificationsJson;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(name = "original_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal originalPrice;

    @Column(name = "discount_percent", nullable = false)
    private Integer discountPercent = 0;

    @Column(name = "stock_quantity", nullable = false)
    private Integer stockQuantity = 0;

    @Column(name = "rating_average", nullable = false, precision = 3, scale = 2)
    private BigDecimal ratingAverage = BigDecimal.ZERO;

    @Column(name = "review_count", nullable = false)
    private Integer reviewCount = 0;

    @Column(name = "sold_count", nullable = false)
    private Integer soldCount = 0;

    @Column(nullable = false)
    private Boolean featured = false;

    @Column(name = "deal_of_day", nullable = false)
    private Boolean dealOfDay = false;

    @Column(nullable = false)
    private Boolean trending = false;

    @Column(name = "new_arrival", nullable = false)
    private Boolean newArrival = false;

    @Column(name = "badge_label", length = 50)
    private String badgeLabel;

    @Column(name = "warranty_info", length = 255)
    private String warrantyInfo;

    @Column(name = "return_policy", length = 255)
    private String returnPolicy;

    @Column(name = "primary_image_url", nullable = false, length = 500)
    private String primaryImageUrl;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public void setSku(String sku) { this.sku = sku; }
    public void setName(String name) { this.name = name; }
    public void setSlug(String slug) { this.slug = slug; }
    public void setBrand(Brand brand) { this.brand = brand; }
    public void setCategory(Category category) { this.category = category; }
    public void setShortDescription(String shortDescription) { this.shortDescription = shortDescription; }
    public void setDescription(String description) { this.description = description; }
    public void setSpecificationsJson(String specificationsJson) { this.specificationsJson = specificationsJson; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public void setOriginalPrice(BigDecimal originalPrice) { this.originalPrice = originalPrice; }
    public void setDiscountPercent(Integer discountPercent) { this.discountPercent = discountPercent; }
    public void setFeatured(Boolean featured) { this.featured = featured; }
    public void setDealOfDay(Boolean dealOfDay) { this.dealOfDay = dealOfDay; }
    public void setTrending(Boolean trending) { this.trending = trending; }
    public void setNewArrival(Boolean newArrival) { this.newArrival = newArrival; }
    public void setBadgeLabel(String badgeLabel) { this.badgeLabel = badgeLabel; }
    public void setWarrantyInfo(String warrantyInfo) { this.warrantyInfo = warrantyInfo; }
    public void setReturnPolicy(String returnPolicy) { this.returnPolicy = returnPolicy; }
    public void setPrimaryImageUrl(String primaryImageUrl) { this.primaryImageUrl = primaryImageUrl; }
    public void setActive(Boolean active) { this.active = active; }
    public void setReviewCount(Integer reviewCount) { this.reviewCount = reviewCount; }
    public void setRatingAverage(BigDecimal ratingAverage) { this.ratingAverage = ratingAverage; }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public String getSlug() {
        return slug;
    }

    public Brand getBrand() {
        return brand;
    }

    public Category getCategory() {
        return category;
    }

    public String getShortDescription() {
        return shortDescription;
    }

    public String getDescription() {
        return description;
    }

    public String getSpecificationsJson() {
        return specificationsJson;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public BigDecimal getOriginalPrice() {
        return originalPrice;
    }

    public Integer getDiscountPercent() {
        return discountPercent;
    }

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public BigDecimal getRatingAverage() {
        return ratingAverage;
    }

    public Integer getReviewCount() {
        return reviewCount;
    }

    public Integer getSoldCount() {
        return soldCount;
    }

    public Boolean getFeatured() {
        return featured;
    }

    public Boolean getDealOfDay() {
        return dealOfDay;
    }

    public Boolean getTrending() {
        return trending;
    }

    public Boolean getNewArrival() {
        return newArrival;
    }

    public String getBadgeLabel() {
        return badgeLabel;
    }

    public String getWarrantyInfo() {
        return warrantyInfo;
    }

    public String getReturnPolicy() {
        return returnPolicy;
    }

    public String getPrimaryImageUrl() {
        return primaryImageUrl;
    }

    public Boolean getActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
