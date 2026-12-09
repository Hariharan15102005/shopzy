package com.shopzy.cart.service;

import com.shopzy.admin.service.StorePricingSettingsService;
import com.shopzy.admin.service.StorePricingSettingsService.PricingSettings;
import com.shopzy.cart.dto.AddCartItemRequest;
import com.shopzy.cart.dto.CartDto;
import com.shopzy.cart.dto.CartItemDto;
import com.shopzy.cart.entity.Cart;
import com.shopzy.cart.entity.CartItem;
import com.shopzy.cart.repository.CartItemRepository;
import com.shopzy.cart.repository.CartRepository;
import com.shopzy.catalog.entity.Product;
import com.shopzy.catalog.entity.ProductVariant;
import com.shopzy.catalog.repository.ProductRepository;
import com.shopzy.catalog.repository.ProductVariantRepository;
import com.shopzy.category.entity.Category;
import com.shopzy.coupon.dto.CouponEvaluationResult;
import com.shopzy.coupon.service.CouponService;
import com.shopzy.coupon.service.CouponService.CartLineBasis;
import com.shopzy.exception.ConflictException;
import com.shopzy.exception.ResourceNotFoundException;
import com.shopzy.inventory.dto.InventoryDto;
import com.shopzy.inventory.service.InventoryService;
import com.shopzy.order.entity.DeliveryOption;
import com.shopzy.user.entity.User;
import com.shopzy.user.repository.UserRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {

    public static final int MAX_QUANTITY_PER_ITEM = 10;

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final UserRepository userRepository;
    private final InventoryService inventoryService;
    private final CouponService couponService;
    private final StorePricingSettingsService storePricingSettingsService;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductRepository productRepository,
            ProductVariantRepository variantRepository,
            UserRepository userRepository,
            InventoryService inventoryService,
            CouponService couponService,
            StorePricingSettingsService storePricingSettingsService
    ) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
        this.userRepository = userRepository;
        this.inventoryService = inventoryService;
        this.couponService = couponService;
        this.storePricingSettingsService = storePricingSettingsService;
    }

    @Transactional
    public CartDto getCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        return buildCartDto(cart, userId);
    }

    @Transactional
    public CartDto addItem(Long userId, AddCartItemRequest request) {
        Cart cart = getOrCreateCart(userId);

        Product product = productRepository.findByIdAndActiveTrue(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found or inactive"));

        ProductVariant variant = null;
        if (request.variantId() != null) {
            variant = variantRepository.findById(request.variantId())
                    .filter(v -> Boolean.TRUE.equals(v.getActive()) && v.getProduct().getId().equals(product.getId()))
                    .orElseThrow(() -> new ResourceNotFoundException("Selected product variant not found"));
        }

        int availableStock = inventoryService.resolveAvailableStock(
                product.getId(),
                variant != null ? variant.getId() : null
        );
        if (availableStock <= 0) {
            throw new ConflictException(product.getName() + " is currently out of stock");
        }

        long targetVariantKey = variant != null ? variant.getId() : 0L;
        CartItem existingItem = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(product.getId())
                        && Objects.equals(i.getVariantKey(), targetVariantKey))
                .findFirst()
                .orElse(null);

        int nextQuantity = (existingItem != null ? existingItem.getQuantity() : 0) + request.quantity();
        validateQuantityAndStock(product.getName(), nextQuantity, availableStock);

        if (existingItem != null) {
            existingItem.setQuantity(nextQuantity);
        } else {
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProduct(product);
            newItem.setVariant(variant);
            newItem.setQuantity(nextQuantity);
            cart.getItems().add(newItem);
        }

        cartRepository.save(cart);
        return buildCartDto(cart, userId);
    }

    @Transactional
    public CartDto updateQuantity(Long userId, Long itemId, int quantity) {
        CartItem item = cartItemRepository.findByIdAndCartUserId(itemId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
        Cart cart = item.getCart();

        if (quantity <= 0) {
            cart.getItems().remove(item);
            cartItemRepository.delete(item);
            cartRepository.save(cart);
            return buildCartDto(cart, userId);
        }

        Long variantId = item.getVariant() != null ? item.getVariant().getId() : null;
        int availableStock = inventoryService.resolveAvailableStock(item.getProduct().getId(), variantId);
        if (availableStock <= 0) {
            throw new ConflictException(item.getProduct().getName() + " is currently out of stock");
        }

        validateQuantityAndStock(item.getProduct().getName(), quantity, availableStock);
        item.setQuantity(quantity);
        cartRepository.save(cart);
        return buildCartDto(cart, userId);
    }

    @Transactional
    public CartDto incrementItem(Long userId, Long itemId) {
        CartItem item = cartItemRepository.findByIdAndCartUserId(itemId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
        return updateQuantity(userId, itemId, item.getQuantity() + 1);
    }

    @Transactional
    public CartDto decrementItem(Long userId, Long itemId) {
        CartItem item = cartItemRepository.findByIdAndCartUserId(itemId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
        return updateQuantity(userId, itemId, item.getQuantity() - 1);
    }

    @Transactional
    public CartDto removeItem(Long userId, Long itemId) {
        CartItem item = cartItemRepository.findByIdAndCartUserId(itemId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
        Cart cart = item.getCart();
        cart.getItems().remove(item);
        cartItemRepository.delete(item);
        cartRepository.save(cart);
        return buildCartDto(cart, userId);
    }

    @Transactional
    public CartDto clearCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        cart.getItems().clear();
        cart.setAppliedCoupon(null);
        cartRepository.save(cart);
        return buildCartDto(cart, userId);
    }

    @Transactional
    public CartDto applyCoupon(Long userId, String code) {
        Cart cart = getOrCreateCart(userId);
        List<CartLineBasis> basis = buildCouponBasis(cart);
        CouponEvaluationResult eval = couponService.evaluateCoupon(userId, code, basis);
        cart.setAppliedCoupon(eval.coupon());
        cartRepository.save(cart);
        return buildCartDto(cart, userId);
    }

    @Transactional
    public CartDto removeCoupon(Long userId) {
        Cart cart = getOrCreateCart(userId);
        cart.setAppliedCoupon(null);
        cartRepository.save(cart);
        return buildCartDto(cart, userId);
    }

    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findWithItemsByUserId(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User account not found"));
                    Cart created = new Cart();
                    created.setUser(user);
                    return cartRepository.save(created);
                });
    }

    private void validateQuantityAndStock(String productName, int requestedQuantity, int availableStock) {
        if (requestedQuantity > MAX_QUANTITY_PER_ITEM) {
            throw new IllegalArgumentException(
                    "Maximum " + MAX_QUANTITY_PER_ITEM + " units allowed per item for " + productName
            );
        }
        if (requestedQuantity > availableStock) {
            throw new ConflictException(
                    "Only " + availableStock + " unit(s) available in stock for " + productName
            );
        }
    }

    private List<CartLineBasis> buildCouponBasis(Cart cart) {
        List<CartLineBasis> basis = new ArrayList<>();
        for (CartItem item : cart.getItems()) {
            Product p = item.getProduct();
            Category cat = p.getCategory();
            Long parentId = cat.getParent() != null ? cat.getParent().getId() : null;
            BigDecimal unitPrice = resolveUnitPrice(p, item.getVariant());
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);
            basis.add(new CartLineBasis(p.getId(), cat.getId(), parentId, lineTotal));
        }
        return basis;
    }

    private CartDto buildCartDto(Cart cart, Long userId) {
        List<CartItemDto> itemDtos = new ArrayList<>();
        List<CartLineBasis> couponBasis = new ArrayList<>();
        BigDecimal mrpTotal = BigDecimal.ZERO;
        BigDecimal subtotal = BigDecimal.ZERO;
        int totalItemsCount = 0;

        for (CartItem item : cart.getItems()) {
            Product p = item.getProduct();
            ProductVariant variant = item.getVariant();

            BigDecimal unitPrice = resolveUnitPrice(p, variant);
            BigDecimal originalUnitPrice = p.getOriginalPrice() != null
                    ? p.getOriginalPrice().max(unitPrice)
                    : unitPrice;
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal lineMrp = originalUnitPrice.multiply(BigDecimal.valueOf(item.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);

            InventoryDto inv = inventoryService.getInventoryByProductId(p.getId());
            int availableStock = variant != null
                    ? Math.min(inv.availableStock(), variant.getStockQuantity())
                    : inv.availableStock();
            boolean inStock = availableStock > 0;
            boolean lowStock = inStock && availableStock <= inv.lowStockThreshold();
            String stockStatus = !inStock ? "OUT_OF_STOCK" : (lowStock ? "LOW_STOCK" : "IN_STOCK");

            String variantLabel = null;
            if (variant != null) {
                List<String> parts = new ArrayList<>();
                if (variant.getColor() != null && !variant.getColor().isBlank()) {
                    parts.add(variant.getColor());
                }
                if (variant.getSize() != null && !variant.getSize().isBlank()) {
                    parts.add(variant.getSize());
                }
                variantLabel = parts.isEmpty() ? variant.getVariantSku() : String.join(" · ", parts);
            }

            itemDtos.add(new CartItemDto(
                    item.getId(),
                    p.getId(),
                    p.getSlug(),
                    variant != null ? variant.getVariantSku() : p.getSku(),
                    p.getName(),
                    p.getBrand().getName(),
                    p.getCategory().getSlug(),
                    p.getPrimaryImageUrl(),
                    variant != null ? variant.getId() : null,
                    variantLabel,
                    unitPrice.setScale(2, RoundingMode.HALF_UP),
                    originalUnitPrice.setScale(2, RoundingMode.HALF_UP),
                    lineTotal,
                    item.getQuantity(),
                    availableStock,
                    Math.min(MAX_QUANTITY_PER_ITEM, Math.max(0, availableStock)),
                    inStock,
                    lowStock,
                    stockStatus
            ));

            Category cat = p.getCategory();
            Long parentId = cat.getParent() != null ? cat.getParent().getId() : null;
            couponBasis.add(new CartLineBasis(p.getId(), cat.getId(), parentId, lineTotal));

            mrpTotal = mrpTotal.add(lineMrp);
            subtotal = subtotal.add(lineTotal);
            totalItemsCount += item.getQuantity();
        }

        BigDecimal productSavings = mrpTotal.subtract(subtotal).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

        String appliedCode = null;
        String appliedTitle = null;
        BigDecimal couponDiscount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        String couponNotice = null;

        if (cart.getAppliedCoupon() != null) {
            if (couponBasis.isEmpty()) {
                cart.setAppliedCoupon(null);
                cartRepository.save(cart);
            } else {
                String currentCode = cart.getAppliedCoupon().getCode();
                CouponService.CouponCheckOutcome outcome = couponService.checkCoupon(
                        userId,
                        currentCode,
                        couponBasis
                );
                if (outcome.valid()) {
                    appliedCode = outcome.result().code();
                    appliedTitle = outcome.result().title();
                    couponDiscount = outcome.result().discountAmount();
                } else {
                    cart.setAppliedCoupon(null);
                    cartRepository.save(cart);
                    couponNotice = "Coupon " + currentCode + " was removed: " + outcome.errorMessage();
                }
            }
        }

        PricingSettings pricingSettings = storePricingSettingsService.getPricingSettings();
        BigDecimal discountedSubtotal = subtotal.subtract(couponDiscount).max(BigDecimal.ZERO);
        BigDecimal shippingEstimate = storePricingSettingsService.calculateShippingFee(
                DeliveryOption.STANDARD, discountedSubtotal, pricingSettings);
        BigDecimal grandTotal = discountedSubtotal.add(shippingEstimate).setScale(2, RoundingMode.HALF_UP);

        return new CartDto(
                cart.getId(),
                itemDtos,
                totalItemsCount,
                mrpTotal.setScale(2, RoundingMode.HALF_UP),
                productSavings,
                subtotal.setScale(2, RoundingMode.HALF_UP),
                appliedCode,
                appliedTitle,
                couponDiscount,
                couponNotice,
                shippingEstimate,
                pricingSettings.freeShippingThreshold(),
                grandTotal
        );
    }

    private BigDecimal resolveUnitPrice(Product product, ProductVariant variant) {
        if (variant != null && variant.getPriceOverride() != null) {
            return variant.getPriceOverride();
        }
        return product.getPrice();
    }
}
