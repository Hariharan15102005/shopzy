package com.shopzy.inventory.service;

import com.shopzy.catalog.entity.Product;
import com.shopzy.catalog.entity.ProductVariant;
import com.shopzy.catalog.repository.ProductRepository;
import com.shopzy.catalog.repository.ProductVariantRepository;
import com.shopzy.common.dto.PagedResponse;
import com.shopzy.exception.ConflictException;
import com.shopzy.exception.ResourceNotFoundException;
import com.shopzy.inventory.dto.InventoryDto;
import com.shopzy.inventory.dto.InventoryTransactionDto;
import com.shopzy.inventory.dto.StockAdjustmentRequest;
import com.shopzy.inventory.entity.Inventory;
import com.shopzy.inventory.entity.InventoryTransaction;
import com.shopzy.inventory.entity.InventoryTransactionType;
import com.shopzy.inventory.repository.InventoryRepository;
import com.shopzy.inventory.repository.InventoryTransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final InventoryTransactionRepository transactionRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;

    public InventoryService(
            InventoryRepository inventoryRepository,
            InventoryTransactionRepository transactionRepository,
            ProductRepository productRepository,
            ProductVariantRepository variantRepository
    ) {
        this.inventoryRepository = inventoryRepository;
        this.transactionRepository = transactionRepository;
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
    }

    @Transactional(readOnly = true)
    public InventoryDto getInventoryByProductId(Long productId) {
        Inventory inv = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory record not found for product: " + productId));
        return toDto(inv);
    }

    @Transactional(readOnly = true)
    public PagedResponse<InventoryDto> listInventory(boolean lowStockOnly, int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 50);
        PageRequest pageable = PageRequest.of(safePage, safeSize);
        Page<InventoryDto> result = (lowStockOnly
                ? inventoryRepository.findLowStockItems(pageable)
                : inventoryRepository.findAllByOrderByAvailableStockAscIdAsc(pageable))
                .map(this::toDto);
        return PagedResponse.from(result);
    }

    @Transactional(readOnly = true)
    public PagedResponse<InventoryTransactionDto> getTransactions(Long productId, int page, int size) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Product not found with id: " + productId);
        }
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 50);
        Page<InventoryTransactionDto> result = transactionRepository
                .findByProductIdOrderByCreatedAtDescIdDesc(productId, PageRequest.of(safePage, safeSize))
                .map(this::toTransactionDto);
        return PagedResponse.from(result);
    }

    /**
     * Validates that the requested quantity does not exceed available stock for the product (and optional variant).
     */
    @Transactional(readOnly = true)
    public int resolveAvailableStock(Long productId, Long variantId) {
        Inventory inv = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory record not found for product: " + productId));
        int available = inv.getAvailableStock();
        if (variantId != null) {
            ProductVariant variant = variantRepository.findById(variantId)
                    .filter(v -> Boolean.TRUE.equals(v.getActive()) && v.getProduct().getId().equals(productId))
                    .orElseThrow(() -> new ResourceNotFoundException("Selected product variant not found"));
            available = Math.min(available, variant.getStockQuantity());
        }
        return available;
    }

    @Transactional
    public InventoryDto adjustStock(Long productId, StockAdjustmentRequest request, Long actorUserId) {
        Inventory inv = lockOrCreateInventory(productId);
        int beforeAvailable = inv.getAvailableStock();
        int beforeReserved = inv.getReservedStock();

        if (request.lowStockThreshold() != null) {
            inv.setLowStockThreshold(request.lowStockThreshold());
        }

        int delta = request.delta();
        int nextAvailable = beforeAvailable + delta;
        if (nextAvailable < 0) {
            throw new ConflictException(
                    "Cannot deduct " + Math.abs(delta) + " units; only " + beforeAvailable + " available"
            );
        }

        inv.setAvailableStock(nextAvailable);
        inv.getProduct().setStockQuantity(nextAvailable);
        Inventory saved = inventoryRepository.save(inv);

        if (delta != 0) {
            InventoryTransactionType type = delta > 0
                    ? InventoryTransactionType.ADJUSTMENT_ADD
                    : InventoryTransactionType.ADJUSTMENT_DEDUCT;
            recordTransaction(
                    saved,
                    type,
                    delta,
                    beforeAvailable,
                    nextAvailable,
                    beforeReserved,
                    beforeReserved,
                    "ADMIN_ADJUSTMENT",
                    "PROD-" + productId,
                    request.notes() != null && !request.notes().isBlank()
                            ? request.notes().trim()
                            : "Manual inventory adjustment",
                    actorUserId
            );
        }

        return toDto(saved);
    }

    @Transactional
    public InventoryDto reserveStock(
            Long productId,
            int quantity,
            String referenceType,
            String referenceId,
            Long actorUserId
    ) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Reservation quantity must be positive");
        }
        Inventory inv = lockOrCreateInventory(productId);
        int beforeAvailable = inv.getAvailableStock();
        int beforeReserved = inv.getReservedStock();

        if (beforeAvailable < quantity) {
            throw new ConflictException(
                    "Insufficient stock for " + inv.getProduct().getName() + ": requested "
                            + quantity + ", available " + beforeAvailable
            );
        }

        int nextAvailable = beforeAvailable - quantity;
        int nextReserved = beforeReserved + quantity;
        inv.setAvailableStock(nextAvailable);
        inv.setReservedStock(nextReserved);
        inv.getProduct().setStockQuantity(nextAvailable);
        Inventory saved = inventoryRepository.save(inv);

        recordTransaction(
                saved,
                InventoryTransactionType.RESERVE,
                -quantity,
                beforeAvailable,
                nextAvailable,
                beforeReserved,
                nextReserved,
                referenceType != null ? referenceType : "STOCK_RESERVATION",
                referenceId,
                "Reserved stock units",
                actorUserId
        );

        return toDto(saved);
    }

    @Transactional
    public InventoryDto releaseReservedStock(
            Long productId,
            int quantity,
            String referenceType,
            String referenceId,
            Long actorUserId
    ) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Release quantity must be positive");
        }
        Inventory inv = lockOrCreateInventory(productId);
        int beforeAvailable = inv.getAvailableStock();
        int beforeReserved = inv.getReservedStock();

        if (beforeReserved < quantity) {
            throw new ConflictException(
                    "Cannot release " + quantity + " units; only " + beforeReserved + " currently reserved"
            );
        }

        int nextAvailable = beforeAvailable + quantity;
        int nextReserved = beforeReserved - quantity;
        inv.setAvailableStock(nextAvailable);
        inv.setReservedStock(nextReserved);
        inv.getProduct().setStockQuantity(nextAvailable);
        Inventory saved = inventoryRepository.save(inv);

        recordTransaction(
                saved,
                InventoryTransactionType.RELEASE,
                quantity,
                beforeAvailable,
                nextAvailable,
                beforeReserved,
                nextReserved,
                referenceType != null ? referenceType : "STOCK_RELEASE",
                referenceId,
                "Released reserved stock back to available",
                actorUserId
        );

        return toDto(saved);
    }

    @Transactional
    public InventoryDto commitReservedStock(
            Long productId,
            int quantity,
            String referenceType,
            String referenceId,
            Long actorUserId
    ) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Commit quantity must be positive");
        }
        Inventory inv = lockOrCreateInventory(productId);
        int beforeAvailable = inv.getAvailableStock();
        int beforeReserved = inv.getReservedStock();

        if (beforeReserved < quantity) {
            throw new ConflictException(
                    "Cannot commit " + quantity + " units; only " + beforeReserved + " reserved"
            );
        }

        int nextReserved = beforeReserved - quantity;
        inv.setReservedStock(nextReserved);
        Inventory saved = inventoryRepository.save(inv);

        recordTransaction(
                saved,
                InventoryTransactionType.COMMIT_SALE,
                -quantity,
                beforeAvailable,
                beforeAvailable,
                beforeReserved,
                nextReserved,
                referenceType != null ? referenceType : "SALE_COMMIT",
                referenceId,
                "Committed reserved stock for fulfilled sale",
                actorUserId
        );

        return toDto(saved);
    }

    private Inventory lockOrCreateInventory(Long productId) {
        return inventoryRepository.findByProductIdForUpdate(productId)
                .orElseGet(() -> {
                    Product product = productRepository.findById(productId)
                            .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));
                    Inventory created = new Inventory();
                    created.setProduct(product);
                    created.setAvailableStock(product.getStockQuantity());
                    created.setReservedStock(0);
                    created.setLowStockThreshold(10);
                    return inventoryRepository.save(created);
                });
    }

    private void recordTransaction(
            Inventory inventory,
            InventoryTransactionType type,
            int delta,
            int availableBefore,
            int availableAfter,
            int reservedBefore,
            int reservedAfter,
            String referenceType,
            String referenceId,
            String notes,
            Long actorUserId
    ) {
        InventoryTransaction tx = new InventoryTransaction();
        tx.setInventory(inventory);
        tx.setProduct(inventory.getProduct());
        tx.setTransactionType(type);
        tx.setQuantityDelta(delta);
        tx.setAvailableBefore(availableBefore);
        tx.setAvailableAfter(availableAfter);
        tx.setReservedBefore(reservedBefore);
        tx.setReservedAfter(reservedAfter);
        tx.setReferenceType(referenceType);
        tx.setReferenceId(referenceId);
        tx.setNotes(notes);
        tx.setActorUserId(actorUserId);
        transactionRepository.save(tx);
    }

    public InventoryDto toDto(Inventory inv) {
        Product p = inv.getProduct();
        return new InventoryDto(
                inv.getId(),
                p.getId(),
                p.getSku(),
                p.getName(),
                inv.getAvailableStock(),
                inv.getReservedStock(),
                inv.getLowStockThreshold(),
                inv.isInStock(),
                inv.isLowStock(),
                inv.resolveStockStatus(),
                inv.getVersion(),
                inv.getUpdatedAt()
        );
    }

    private InventoryTransactionDto toTransactionDto(InventoryTransaction tx) {
        return new InventoryTransactionDto(
                tx.getId(),
                tx.getProduct().getId(),
                tx.getTransactionType().name(),
                tx.getQuantityDelta(),
                tx.getAvailableBefore(),
                tx.getAvailableAfter(),
                tx.getReservedBefore(),
                tx.getReservedAfter(),
                tx.getReferenceType(),
                tx.getReferenceId(),
                tx.getNotes(),
                tx.getActorUserId(),
                tx.getCreatedAt()
        );
    }
}
