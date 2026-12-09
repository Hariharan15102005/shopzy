package com.shopzy.admin.service;

import com.shopzy.admin.dto.AdminDtos.AdminBrandDto;
import com.shopzy.admin.dto.AdminDtos.AdminCategoryDto;
import com.shopzy.admin.dto.AdminDtos.AdminProductDto;
import com.shopzy.admin.dto.AdminRequests.BrandUpsertRequest;
import com.shopzy.admin.dto.AdminRequests.CategoryUpsertRequest;
import com.shopzy.admin.dto.AdminRequests.ProductUpsertRequest;
import com.shopzy.brand.entity.Brand;
import com.shopzy.brand.repository.BrandRepository;
import com.shopzy.catalog.entity.Product;
import com.shopzy.catalog.repository.ProductRepository;
import com.shopzy.category.entity.Category;
import com.shopzy.category.repository.CategoryRepository;
import com.shopzy.common.dto.PagedResponse;
import com.shopzy.exception.ConflictException;
import com.shopzy.exception.ResourceNotFoundException;
import com.shopzy.inventory.dto.StockAdjustmentRequest;
import com.shopzy.inventory.entity.Inventory;
import com.shopzy.inventory.entity.InventoryTransaction;
import com.shopzy.inventory.entity.InventoryTransactionType;
import com.shopzy.inventory.repository.InventoryRepository;
import com.shopzy.inventory.repository.InventoryTransactionRepository;
import com.shopzy.inventory.service.InventoryService;
import com.shopzy.security.ShopzyUserDetails;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminCatalogService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final InventoryRepository inventoryRepository;
    private final InventoryTransactionRepository inventoryTransactionRepository;
    private final InventoryService inventoryService;
    private final AuditLogService auditLogService;

    public AdminCatalogService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            BrandRepository brandRepository,
            InventoryRepository inventoryRepository,
            InventoryTransactionRepository inventoryTransactionRepository,
            InventoryService inventoryService,
            AuditLogService auditLogService
    ) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
        this.inventoryRepository = inventoryRepository;
        this.inventoryTransactionRepository = inventoryTransactionRepository;
        this.inventoryService = inventoryService;
        this.auditLogService = auditLogService;
    }

    // --- PRODUCTS ---

    @Transactional(readOnly = true)
    public PagedResponse<AdminProductDto> listProducts(String q, Boolean activeOnly, int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 50);
        Page<AdminProductDto> res = productRepository
                .searchForAdmin(q, activeOnly, PageRequest.of(safePage, safeSize))
                .map(this::toProductDto);
        return PagedResponse.from(res);
    }

    @Transactional
    public AdminProductDto createProduct(ProductUpsertRequest req, ShopzyUserDetails actor) {
        String sku = req.sku().trim().toUpperCase();
        String slug = req.slug().trim().toLowerCase();
        if (productRepository.existsBySkuIgnoreCase(sku)) {
            throw new ConflictException("SKU already exists: " + sku);
        }
        if (productRepository.existsBySlugIgnoreCase(slug)) {
            throw new ConflictException("Product slug already exists: " + slug);
        }

        Brand brand = brandRepository.findById(req.brandId())
                .orElseThrow(() -> new ResourceNotFoundException("Brand not found"));
        Category category = categoryRepository.findById(req.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        int initialStock = req.stockQuantity() != null ? req.stockQuantity() : 0;
        Product p = new Product();
        applyProductFields(p, req, sku, slug, brand, category);
        p.setStockQuantity(initialStock);
        Product saved = productRepository.save(p);

        Inventory inv = new Inventory();
        inv.setProduct(saved);
        inv.setAvailableStock(initialStock);
        inv.setReservedStock(0);
        inv.setLowStockThreshold(10);
        Inventory savedInv = inventoryRepository.save(inv);

        if (initialStock > 0) {
            InventoryTransaction tx = new InventoryTransaction();
            tx.setInventory(savedInv);
            tx.setProduct(saved);
            tx.setTransactionType(InventoryTransactionType.INITIAL_SEED);
            tx.setQuantityDelta(initialStock);
            tx.setAvailableBefore(0);
            tx.setAvailableAfter(initialStock);
            tx.setReservedBefore(0);
            tx.setReservedAfter(0);
            tx.setReferenceType("ADMIN_PRODUCT_CREATE");
            tx.setReferenceId("PROD-" + saved.getId());
            tx.setNotes("Initial stock on admin product creation");
            tx.setActorUserId(actor.getUserId());
            inventoryTransactionRepository.save(tx);
        }

        auditLogService.record(actor, "PRODUCT_CREATED", "PRODUCT", String.valueOf(saved.getId()),
                "Created product " + saved.getSku() + " (" + saved.getName() + ")");
        return toProductDto(saved);
    }

    @Transactional
    public AdminProductDto updateProduct(Long productId, ProductUpsertRequest req, ShopzyUserDetails actor) {
        Product p = productRepository.findWithDetailsById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        String sku = req.sku().trim().toUpperCase();
        String slug = req.slug().trim().toLowerCase();
        if (!p.getSku().equalsIgnoreCase(sku) && productRepository.existsBySkuIgnoreCase(sku)) {
            throw new ConflictException("SKU already exists: " + sku);
        }
        if (!p.getSlug().equalsIgnoreCase(slug) && productRepository.existsBySlugIgnoreCase(slug)) {
            throw new ConflictException("Slug already exists: " + slug);
        }

        Brand brand = brandRepository.findById(req.brandId())
                .orElseThrow(() -> new ResourceNotFoundException("Brand not found"));
        Category category = categoryRepository.findById(req.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        applyProductFields(p, req, sku, slug, brand, category);
        Product saved = productRepository.save(p);

        if (req.stockQuantity() != null && !req.stockQuantity().equals(saved.getStockQuantity())) {
            int delta = req.stockQuantity() - saved.getStockQuantity();
            inventoryService.adjustStock(
                    saved.getId(),
                    new StockAdjustmentRequest(delta, null, "Updated via Admin Product Editor"),
                    actor.getUserId()
            );
        }

        auditLogService.record(actor, "PRODUCT_UPDATED", "PRODUCT", String.valueOf(saved.getId()),
                "Updated product " + saved.getSku());
        return toProductDto(saved);
    }

    @Transactional
    public AdminProductDto setProductActive(Long productId, boolean active, ShopzyUserDetails actor) {
        Product p = productRepository.findWithDetailsById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        p.setActive(active);
        Product saved = productRepository.save(p);
        auditLogService.record(actor, active ? "PRODUCT_ACTIVATED" : "PRODUCT_DEACTIVATED",
                "PRODUCT", String.valueOf(productId), "Active=" + active);
        return toProductDto(saved);
    }

    // --- CATEGORIES ---

    @Transactional(readOnly = true)
    public List<AdminCategoryDto> listCategories() {
        Map<Long, Long> counts = new HashMap<>();
        for (Object[] row : categoryRepository.countActiveProductsByCategoryId()) {
            counts.put((Long) row[0], (Long) row[1]);
        }
        return categoryRepository.findAllByOrderByDisplayOrderAscNameAsc()
                .stream()
                .map(c -> toCategoryDto(c, counts.getOrDefault(c.getId(), 0L)))
                .toList();
    }

    @Transactional
    public AdminCategoryDto createCategory(CategoryUpsertRequest req, ShopzyUserDetails actor) {
        String slug = req.slug().trim().toLowerCase();
        if (categoryRepository.existsBySlugIgnoreCase(slug)) {
            throw new ConflictException("Category slug already exists: " + slug);
        }

        Category cat = new Category();
        applyCategoryFields(cat, req, slug);
        Category saved = categoryRepository.save(cat);
        auditLogService.record(actor, "CATEGORY_CREATED", "CATEGORY", String.valueOf(saved.getId()),
                "Created category " + saved.getName());
        return toCategoryDto(saved, 0L);
    }

    @Transactional
    public AdminCategoryDto updateCategory(Long id, CategoryUpsertRequest req, ShopzyUserDetails actor) {
        Category cat = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        String slug = req.slug().trim().toLowerCase();
        if (!cat.getSlug().equalsIgnoreCase(slug) && categoryRepository.existsBySlugIgnoreCase(slug)) {
            throw new ConflictException("Category slug already exists: " + slug);
        }
        if (req.parentId() != null && req.parentId().equals(id)) {
            throw new IllegalArgumentException("Category cannot be its own parent");
        }
        applyCategoryFields(cat, req, slug);
        Category saved = categoryRepository.save(cat);
        auditLogService.record(actor, "CATEGORY_UPDATED", "CATEGORY", String.valueOf(saved.getId()),
                "Updated category " + saved.getName());
        return toCategoryDto(saved, 0L);
    }

    // --- BRANDS ---

    @Transactional(readOnly = true)
    public List<AdminBrandDto> listBrands() {
        Map<Long, Long> counts = new HashMap<>();
        for (Object[] row : brandRepository.countActiveProductsByBrandId()) {
            counts.put((Long) row[0], (Long) row[1]);
        }
        return brandRepository.findAllByOrderByNameAsc()
                .stream()
                .map(b -> toBrandDto(b, counts.getOrDefault(b.getId(), 0L)))
                .toList();
    }

    @Transactional
    public AdminBrandDto createBrand(BrandUpsertRequest req, ShopzyUserDetails actor) {
        String name = req.name().trim();
        String slug = req.slug().trim().toLowerCase();
        if (brandRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Brand name already exists: " + name);
        }
        if (brandRepository.existsBySlugIgnoreCase(slug)) {
            throw new ConflictException("Brand slug already exists: " + slug);
        }
        Brand b = new Brand();
        b.setName(name);
        b.setSlug(slug);
        b.setTagline(req.tagline() != null ? req.tagline().trim() : null);
        b.setLogoUrl(req.logoUrl() != null ? req.logoUrl().trim() : null);
        b.setActive(req.active() == null || req.active());
        Brand saved = brandRepository.save(b);
        auditLogService.record(actor, "BRAND_CREATED", "BRAND", String.valueOf(saved.getId()),
                "Created brand " + saved.getName());
        return toBrandDto(saved, 0L);
    }

    @Transactional
    public AdminBrandDto updateBrand(Long id, BrandUpsertRequest req, ShopzyUserDetails actor) {
        Brand b = brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Brand not found"));
        String name = req.name().trim();
        String slug = req.slug().trim().toLowerCase();
        if (!b.getName().equalsIgnoreCase(name) && brandRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Brand name already exists: " + name);
        }
        if (!b.getSlug().equalsIgnoreCase(slug) && brandRepository.existsBySlugIgnoreCase(slug)) {
            throw new ConflictException("Brand slug already exists: " + slug);
        }
        b.setName(name);
        b.setSlug(slug);
        b.setTagline(req.tagline() != null ? req.tagline().trim() : null);
        b.setLogoUrl(req.logoUrl() != null ? req.logoUrl().trim() : null);
        if (req.active() != null) {
            b.setActive(req.active());
        }
        Brand saved = brandRepository.save(b);
        auditLogService.record(actor, "BRAND_UPDATED", "BRAND", String.valueOf(saved.getId()),
                "Updated brand " + saved.getName());
        return toBrandDto(saved, 0L);
    }

    private void applyProductFields(
            Product p,
            ProductUpsertRequest req,
            String sku,
            String slug,
            Brand brand,
            Category category
    ) {
        BigDecimal price = req.price().setScale(2, RoundingMode.HALF_UP);
        BigDecimal orig = req.originalPrice().max(price).setScale(2, RoundingMode.HALF_UP);
        int discountPct = orig.compareTo(price) > 0
                ? orig.subtract(price).multiply(BigDecimal.valueOf(100))
                        .divide(orig, 0, RoundingMode.HALF_UP).intValue()
                : 0;

        p.setSku(sku);
        p.setName(req.name().trim());
        p.setSlug(slug);
        p.setBrand(brand);
        p.setCategory(category);
        p.setShortDescription(req.shortDescription().trim());
        p.setDescription(req.description().trim());
        p.setPrice(price);
        p.setOriginalPrice(orig);
        p.setDiscountPercent(discountPct);
        p.setFeatured(Boolean.TRUE.equals(req.featured()));
        p.setDealOfDay(Boolean.TRUE.equals(req.dealOfDay()));
        p.setTrending(Boolean.TRUE.equals(req.trending()));
        p.setNewArrival(Boolean.TRUE.equals(req.newArrival()));
        p.setBadgeLabel(req.badgeLabel() != null && !req.badgeLabel().isBlank() ? req.badgeLabel().trim() : null);
        p.setWarrantyInfo(req.warrantyInfo() != null && !req.warrantyInfo().isBlank() ? req.warrantyInfo().trim() : null);
        p.setReturnPolicy(req.returnPolicy() != null && !req.returnPolicy().isBlank() ? req.returnPolicy().trim() : null);
        p.setPrimaryImageUrl(req.primaryImageUrl().trim());
        if (req.active() != null) {
            p.setActive(req.active());
        }
    }

    private void applyCategoryFields(Category cat, CategoryUpsertRequest req, String slug) {
        Category parent = null;
        if (req.parentId() != null) {
            parent = categoryRepository.findById(req.parentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent category not found"));
        }
        cat.setParent(parent);
        cat.setName(req.name().trim());
        cat.setSlug(slug);
        cat.setDescription(req.description() != null ? req.description().trim() : null);
        cat.setImageUrl(req.imageUrl() != null ? req.imageUrl().trim() : null);
        cat.setIconName(req.iconName() != null ? req.iconName().trim() : null);
        cat.setDisplayOrder(req.displayOrder() != null ? req.displayOrder() : 0);
        if (req.active() != null) {
            cat.setActive(req.active());
        }
    }

    private AdminProductDto toProductDto(Product p) {
        return new AdminProductDto(
                p.getId(), p.getSku(), p.getName(), p.getSlug(),
                p.getBrand().getId(), p.getBrand().getName(),
                p.getCategory().getId(), p.getCategory().getName(),
                p.getShortDescription(), p.getDescription(),
                p.getPrice(), p.getOriginalPrice(), p.getDiscountPercent(),
                p.getStockQuantity(), p.getSoldCount(), p.getRatingAverage(), p.getReviewCount(),
                Boolean.TRUE.equals(p.getFeatured()), Boolean.TRUE.equals(p.getDealOfDay()),
                Boolean.TRUE.equals(p.getTrending()), Boolean.TRUE.equals(p.getNewArrival()),
                p.getBadgeLabel(), p.getWarrantyInfo(), p.getReturnPolicy(),
                p.getPrimaryImageUrl(), Boolean.TRUE.equals(p.getActive()), p.getUpdatedAt()
        );
    }

    private AdminCategoryDto toCategoryDto(Category c, long count) {
        return new AdminCategoryDto(
                c.getId(),
                c.getParent() != null ? c.getParent().getId() : null,
                c.getParent() != null ? c.getParent().getName() : null,
                c.getName(), c.getSlug(), c.getDescription(), c.getImageUrl(),
                c.getIconName(), c.getDisplayOrder(), Boolean.TRUE.equals(c.getActive()), count
        );
    }

    private AdminBrandDto toBrandDto(Brand b, long count) {
        return new AdminBrandDto(
                b.getId(), b.getName(), b.getSlug(), b.getTagline(),
                b.getLogoUrl(), Boolean.TRUE.equals(b.getActive()), count
        );
    }
}
