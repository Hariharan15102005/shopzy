package com.shopzy.catalog.specification;

import com.shopzy.brand.entity.Brand;
import com.shopzy.catalog.dto.ProductFilterRequest;
import com.shopzy.catalog.entity.Product;
import com.shopzy.category.entity.Category;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

public final class ProductSpecifications {

    private ProductSpecifications() {
    }

    public static Specification<Product> fromFilter(ProductFilterRequest filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isTrue(root.get("active")));

            Join<Product, Brand> brandJoin = root.join("brand", JoinType.INNER);
            Join<Product, Category> categoryJoin = root.join("category", JoinType.INNER);
            Join<Category, Category> parentJoin = categoryJoin.join("parent", JoinType.LEFT);

            if (filter.query() != null && !filter.query().isBlank()) {
                String pattern = "%" + filter.query().trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), pattern),
                        cb.like(cb.lower(root.get("shortDescription")), pattern),
                        cb.like(cb.lower(root.get("sku")), pattern),
                        cb.like(cb.lower(brandJoin.get("name")), pattern),
                        cb.like(cb.lower(categoryJoin.get("name")), pattern),
                        cb.like(cb.lower(parentJoin.get("name")), pattern)
                ));
            }

            if (filter.categorySlug() != null && !filter.categorySlug().isBlank()
                    && !"all".equalsIgnoreCase(filter.categorySlug().trim())) {
                String catSlug = filter.categorySlug().trim().toLowerCase();
                predicates.add(cb.or(
                        cb.equal(cb.lower(categoryJoin.get("slug")), catSlug),
                        cb.equal(cb.lower(parentJoin.get("slug")), catSlug)
                ));
            }

            if (filter.brandSlugOrName() != null && !filter.brandSlugOrName().isBlank()
                    && !"all".equalsIgnoreCase(filter.brandSlugOrName().trim())) {
                List<String> requestedBrands = Arrays.stream(filter.brandSlugOrName().split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .map(String::toLowerCase)
                        .toList();
                if (!requestedBrands.isEmpty()) {
                    predicates.add(cb.or(
                            cb.lower(brandJoin.get("slug")).in(requestedBrands),
                            cb.lower(brandJoin.get("name")).in(requestedBrands)
                    ));
                }
            }

            if (filter.minPrice() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), filter.minPrice()));
            }
            if (filter.maxPrice() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), filter.maxPrice()));
            }
            if (filter.minRating() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("ratingAverage"), filter.minRating()));
            }
            if (Boolean.TRUE.equals(filter.inStock())) {
                predicates.add(cb.greaterThan(root.get("stockQuantity"), 0));
            }
            if (filter.minDiscount() != null && filter.minDiscount() > 0) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("discountPercent"), filter.minDiscount()));
            }
            if (Boolean.TRUE.equals(filter.deal())) {
                predicates.add(cb.isTrue(root.get("dealOfDay")));
            }
            if (Boolean.TRUE.equals(filter.trending())) {
                predicates.add(cb.isTrue(root.get("trending")));
            }
            if (Boolean.TRUE.equals(filter.newArrival())) {
                predicates.add(cb.isTrue(root.get("newArrival")));
            }
            if (Boolean.TRUE.equals(filter.featured())) {
                predicates.add(cb.isTrue(root.get("featured")));
            }
            if (Boolean.TRUE.equals(filter.bestSeller())) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("soldCount"), 400));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
