package com.shopzy.catalog.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopzy.catalog.dto.ProductDetailDto;
import com.shopzy.catalog.dto.ProductImageDto;
import com.shopzy.catalog.dto.ProductSuggestionDto;
import com.shopzy.catalog.dto.ProductSummaryDto;
import com.shopzy.catalog.dto.ProductVariantDto;
import com.shopzy.catalog.entity.Product;
import com.shopzy.catalog.entity.ProductImage;
import com.shopzy.catalog.entity.ProductVariant;
import com.shopzy.category.entity.Category;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    private static final Logger log = LoggerFactory.getLogger(ProductMapper.class);
    private static final TypeReference<LinkedHashMap<String, String>> MAP_TYPE = new TypeReference<>() {};

    private final ObjectMapper objectMapper;

    public ProductMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public ProductSummaryDto toSummaryDto(Product p) {
        Category cat = p.getCategory();
        Category parent = cat.getParent();
        return new ProductSummaryDto(
                p.getId(),
                p.getSku(),
                p.getName(),
                p.getSlug(),
                p.getBrand().getName(),
                p.getBrand().getSlug(),
                cat.getName(),
                cat.getSlug(),
                parent != null ? parent.getName() : cat.getName(),
                parent != null ? parent.getSlug() : cat.getSlug(),
                p.getPrice(),
                p.getOriginalPrice(),
                p.getDiscountPercent(),
                p.getRatingAverage(),
                p.getReviewCount(),
                p.getStockQuantity(),
                p.getStockQuantity() > 0,
                p.getBadgeLabel(),
                p.getPrimaryImageUrl(),
                Boolean.TRUE.equals(p.getDealOfDay()),
                Boolean.TRUE.equals(p.getTrending()),
                Boolean.TRUE.equals(p.getNewArrival())
        );
    }

    public ProductDetailDto toDetailDto(
            Product p,
            List<ProductImage> images,
            List<ProductVariant> variants
    ) {
        Category cat = p.getCategory();
        Category parent = cat.getParent();

        List<ProductImageDto> imageDtos = images.stream()
                .map(img -> new ProductImageDto(
                        img.getId(),
                        img.getImageUrl(),
                        img.getAltText(),
                        img.getSortOrder(),
                        Boolean.TRUE.equals(img.getIsPrimary())
                ))
                .toList();

        if (imageDtos.isEmpty()) {
            imageDtos = List.of(new ProductImageDto(0L, p.getPrimaryImageUrl(), p.getName(), 0, true));
        }

        List<ProductVariantDto> variantDtos = variants.stream()
                .map(v -> new ProductVariantDto(
                        v.getId(),
                        v.getVariantSku(),
                        v.getColor(),
                        v.getSize(),
                        v.getPriceOverride(),
                        v.getStockQuantity()
                ))
                .toList();

        return new ProductDetailDto(
                p.getId(),
                p.getSku(),
                p.getName(),
                p.getSlug(),
                p.getBrand().getName(),
                p.getBrand().getSlug(),
                cat.getName(),
                cat.getSlug(),
                parent != null ? parent.getName() : cat.getName(),
                parent != null ? parent.getSlug() : cat.getSlug(),
                p.getShortDescription(),
                p.getDescription(),
                parseSpecs(p.getSpecificationsJson()),
                p.getPrice(),
                p.getOriginalPrice(),
                p.getDiscountPercent(),
                p.getRatingAverage(),
                p.getReviewCount(),
                p.getStockQuantity(),
                p.getStockQuantity() > 0,
                p.getBadgeLabel(),
                p.getWarrantyInfo(),
                p.getReturnPolicy(),
                p.getPrimaryImageUrl(),
                imageDtos,
                variantDtos
        );
    }

    public ProductSuggestionDto toSuggestionDto(Product p) {
        return new ProductSuggestionDto(
                p.getId(),
                p.getName(),
                p.getSlug(),
                p.getBrand().getName(),
                p.getCategory().getName(),
                p.getPrice(),
                p.getPrimaryImageUrl()
        );
    }

    private Map<String, String> parseSpecs(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyMap();
        }
        try {
            return objectMapper.readValue(json, MAP_TYPE);
        } catch (Exception ex) {
            log.warn("Failed to parse product specifications JSON: {}", ex.getMessage());
            return Collections.emptyMap();
        }
    }
}
