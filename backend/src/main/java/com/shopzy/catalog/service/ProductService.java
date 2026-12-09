package com.shopzy.catalog.service;

import com.shopzy.catalog.dto.ProductDetailDto;
import com.shopzy.catalog.dto.ProductFilterRequest;
import com.shopzy.catalog.dto.ProductSuggestionDto;
import com.shopzy.catalog.dto.ProductSummaryDto;
import com.shopzy.catalog.entity.Product;
import com.shopzy.catalog.entity.ProductImage;
import com.shopzy.catalog.entity.ProductVariant;
import com.shopzy.catalog.mapper.ProductMapper;
import com.shopzy.catalog.repository.ProductImageRepository;
import com.shopzy.catalog.repository.ProductRepository;
import com.shopzy.catalog.repository.ProductVariantRepository;
import com.shopzy.catalog.specification.ProductSpecifications;
import com.shopzy.common.dto.PagedResponse;
import com.shopzy.exception.ResourceNotFoundException;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private static final int MAX_PAGE_SIZE = 48;

    private final ProductRepository productRepository;
    private final ProductImageRepository productImageRepository;
    private final ProductVariantRepository productVariantRepository;
    private final ProductMapper productMapper;

    public ProductService(
            ProductRepository productRepository,
            ProductImageRepository productImageRepository,
            ProductVariantRepository productVariantRepository,
            ProductMapper productMapper
    ) {
        this.productRepository = productRepository;
        this.productImageRepository = productImageRepository;
        this.productVariantRepository = productVariantRepository;
        this.productMapper = productMapper;
    }

    public PagedResponse<ProductSummaryDto> searchProducts(
            ProductFilterRequest filter,
            int page,
            int size
    ) {
        if (filter.minPrice() != null && filter.maxPrice() != null
                && filter.minPrice().compareTo(filter.maxPrice()) > 0) {
            throw new IllegalArgumentException("minPrice cannot exceed maxPrice");
        }

        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), MAX_PAGE_SIZE);
        Pageable pageable = PageRequest.of(safePage, safeSize, resolveSort(filter.sort()));

        Page<ProductSummaryDto> resultPage = productRepository
                .findAll(ProductSpecifications.fromFilter(filter), pageable)
                .map(productMapper::toSummaryDto);

        return PagedResponse.from(resultPage);
    }

    public ProductDetailDto getProductById(Long id) {
        Product product = productRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return loadProductDetail(product);
    }

    public ProductDetailDto getProductBySlug(String slug) {
        Product product = productRepository.findBySlugAndActiveTrue(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + slug));
        return loadProductDetail(product);
    }

    public List<ProductSummaryDto> getRelatedProducts(Long id, int limit) {
        Product product = productRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        Long categoryId = product.getCategory().getId();
        Long parentId = product.getCategory().getParent() != null
                ? product.getCategory().getParent().getId()
                : categoryId;

        int safeLimit = Math.min(Math.max(1, limit), 12);
        return productRepository
                .findRelatedProducts(product.getId(), categoryId, parentId, PageRequest.of(0, safeLimit))
                .stream()
                .map(productMapper::toSummaryDto)
                .toList();
    }

    public List<ProductSuggestionDto> getSuggestions(String query, String categorySlug) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        ProductFilterRequest filter = new ProductFilterRequest(
                query.trim(),
                categorySlug,
                null, null, null, null, null, null, null, null, null, null, null,
                "bestselling"
        );
        return productRepository
                .findAll(ProductSpecifications.fromFilter(filter), PageRequest.of(0, 6))
                .stream()
                .map(productMapper::toSuggestionDto)
                .toList();
    }

    private ProductDetailDto loadProductDetail(Product product) {
        List<ProductImage> images = productImageRepository
                .findByProductIdOrderBySortOrderAscIdAsc(product.getId());
        List<ProductVariant> variants = productVariantRepository
                .findByProductIdAndActiveTrueOrderByIdAsc(product.getId());
        return productMapper.toDetailDto(product, images, variants);
    }

    private Sort resolveSort(String sortParam) {
        if (sortParam == null || sortParam.isBlank()) {
            return Sort.by(Sort.Order.desc("featured"), Sort.Order.desc("soldCount"), Sort.Order.asc("id"));
        }
        return switch (sortParam.trim().toLowerCase()) {
            case "price_asc", "price-asc" -> Sort.by(Sort.Order.asc("price"), Sort.Order.asc("id"));
            case "price_desc", "price-desc" -> Sort.by(Sort.Order.desc("price"), Sort.Order.asc("id"));
            case "rating" -> Sort.by(Sort.Order.desc("ratingAverage"), Sort.Order.desc("reviewCount"));
            case "newest" -> Sort.by(Sort.Order.desc("newArrival"), Sort.Order.desc("createdAt"), Sort.Order.desc("id"));
            case "bestselling", "best_selling" -> Sort.by(Sort.Order.desc("soldCount"), Sort.Order.desc("ratingAverage"));
            case "discount" -> Sort.by(Sort.Order.desc("discountPercent"), Sort.Order.desc("ratingAverage"));
            default -> Sort.by(Sort.Order.desc("featured"), Sort.Order.desc("soldCount"), Sort.Order.asc("id"));
        };
    }
}
