package com.shopzy.category.service;

import com.shopzy.category.dto.CategoryDto;
import com.shopzy.category.dto.SubCategoryDto;
import com.shopzy.category.entity.Category;
import com.shopzy.category.repository.CategoryRepository;
import com.shopzy.exception.ResourceNotFoundException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<CategoryDto> getAllMainCategories() {
        Map<Long, Long> counts = loadCategoryCounts();
        return categoryRepository.findByParentIsNullAndActiveTrueOrderByDisplayOrderAscNameAsc()
                .stream()
                .map(cat -> toDto(cat, counts))
                .toList();
    }

    public CategoryDto getCategoryBySlug(String slug) {
        Category category = categoryRepository.findBySlugAndActiveTrue(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + slug));
        Map<Long, Long> counts = loadCategoryCounts();
        return toDto(category, counts);
    }

    private Map<Long, Long> loadCategoryCounts() {
        Map<Long, Long> map = new HashMap<>();
        for (Object[] row : categoryRepository.countActiveProductsByCategoryId()) {
            Long catId = (Long) row[0];
            Long count = (Long) row[1];
            map.put(catId, count);
        }
        return map;
    }

    private CategoryDto toDto(Category category, Map<Long, Long> counts) {
        List<SubCategoryDto> subDtos = category.getChildren().stream()
                .filter(c -> Boolean.TRUE.equals(c.getActive()))
                .map(sub -> new SubCategoryDto(
                        sub.getId(),
                        sub.getName(),
                        sub.getSlug(),
                        sub.getDescription(),
                        counts.getOrDefault(sub.getId(), 0L)
                ))
                .toList();

        long directCount = counts.getOrDefault(category.getId(), 0L);
        long childrenSum = subDtos.stream().mapToLong(SubCategoryDto::productCount).sum();

        return new CategoryDto(
                category.getId(),
                category.getName(),
                category.getSlug(),
                category.getDescription(),
                category.getImageUrl(),
                category.getIconName(),
                directCount + childrenSum,
                subDtos
        );
    }
}
