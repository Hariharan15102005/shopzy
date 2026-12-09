package com.shopzy.brand.service;

import com.shopzy.brand.dto.BrandDto;
import com.shopzy.brand.entity.Brand;
import com.shopzy.brand.repository.BrandRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class BrandService {

    private final BrandRepository brandRepository;

    public BrandService(BrandRepository brandRepository) {
        this.brandRepository = brandRepository;
    }

    public List<BrandDto> getBrands(String categorySlug) {
        Map<Long, Long> counts = new HashMap<>();
        for (Object[] row : brandRepository.countActiveProductsByBrandId()) {
            counts.put((Long) row[0], (Long) row[1]);
        }

        List<Brand> brands = (categorySlug != null && !categorySlug.isBlank())
                ? brandRepository.findActiveByCategorySlug(categorySlug.trim())
                : brandRepository.findByActiveTrueOrderByNameAsc();

        return brands.stream()
                .map(b -> new BrandDto(
                        b.getId(),
                        b.getName(),
                        b.getSlug(),
                        b.getTagline(),
                        b.getLogoUrl(),
                        counts.getOrDefault(b.getId(), 0L)
                ))
                .toList();
    }
}
