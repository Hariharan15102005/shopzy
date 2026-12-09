package com.shopzy.wishlist.service;

import com.shopzy.cart.dto.AddCartItemRequest;
import com.shopzy.cart.dto.CartDto;
import com.shopzy.cart.service.CartService;
import com.shopzy.catalog.entity.Product;
import com.shopzy.catalog.repository.ProductRepository;
import com.shopzy.exception.ResourceNotFoundException;
import com.shopzy.inventory.dto.InventoryDto;
import com.shopzy.inventory.service.InventoryService;
import com.shopzy.user.entity.User;
import com.shopzy.user.repository.UserRepository;
import com.shopzy.wishlist.dto.MoveToCartResponse;
import com.shopzy.wishlist.dto.WishlistDto;
import com.shopzy.wishlist.dto.WishlistItemDto;
import com.shopzy.wishlist.entity.Wishlist;
import com.shopzy.wishlist.entity.WishlistItem;
import com.shopzy.wishlist.repository.WishlistItemRepository;
import com.shopzy.wishlist.repository.WishlistRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final WishlistItemRepository wishlistItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final InventoryService inventoryService;
    private final CartService cartService;

    public WishlistService(
            WishlistRepository wishlistRepository,
            WishlistItemRepository wishlistItemRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            InventoryService inventoryService,
            CartService cartService
    ) {
        this.wishlistRepository = wishlistRepository;
        this.wishlistItemRepository = wishlistItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.inventoryService = inventoryService;
        this.cartService = cartService;
    }

    @Transactional
    public WishlistDto getWishlist(Long userId) {
        Wishlist wishlist = getOrCreateWishlist(userId);
        return toDto(wishlist);
    }

    @Transactional
    public WishlistDto addItem(Long userId, Long productId) {
        Wishlist wishlist = getOrCreateWishlist(userId);
        boolean alreadyPresent = wishlist.getItems().stream()
                .anyMatch(item -> item.getProduct().getId().equals(productId));

        if (!alreadyPresent) {
            Product product = productRepository.findByIdAndActiveTrue(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found or inactive"));
            WishlistItem item = new WishlistItem();
            item.setWishlist(wishlist);
            item.setProduct(product);
            wishlist.getItems().add(item);
            wishlistRepository.save(wishlist);
        }

        return toDto(wishlist);
    }

    @Transactional
    public WishlistDto removeItem(Long userId, Long productId) {
        Wishlist wishlist = getOrCreateWishlist(userId);
        wishlistItemRepository.findByWishlistUserIdAndProductId(userId, productId)
                .ifPresent(item -> {
                    wishlist.getItems().remove(item);
                    wishlistItemRepository.delete(item);
                });
        return toDto(wishlist);
    }

    @Transactional
    public MoveToCartResponse moveToCart(Long userId, Long productId) {
        Wishlist wishlist = getOrCreateWishlist(userId);
        WishlistItem existing = wishlist.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Item not found in wishlist"));

        CartDto updatedCart = cartService.addItem(userId, new AddCartItemRequest(productId, null, 1));
        wishlist.getItems().remove(existing);
        wishlistItemRepository.delete(existing);
        wishlistRepository.save(wishlist);

        return new MoveToCartResponse(toDto(wishlist), updatedCart);
    }

    private Wishlist getOrCreateWishlist(Long userId) {
        return wishlistRepository.findWithItemsByUserId(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User account not found"));
                    Wishlist created = new Wishlist();
                    created.setUser(user);
                    return wishlistRepository.save(created);
                });
    }

    private WishlistDto toDto(Wishlist wishlist) {
        List<WishlistItemDto> items = wishlist.getItems().stream()
                .map(item -> {
                    Product p = item.getProduct();
                    InventoryDto inv = inventoryService.getInventoryByProductId(p.getId());
                    return new WishlistItemDto(
                            item.getId(),
                            p.getId(),
                            p.getSlug(),
                            p.getSku(),
                            p.getName(),
                            p.getBrand().getName(),
                            p.getCategory().getName(),
                            p.getPrimaryImageUrl(),
                            p.getPrice(),
                            p.getOriginalPrice(),
                            p.getDiscountPercent(),
                            inv.availableStock(),
                            inv.inStock(),
                            inv.lowStock(),
                            inv.stockStatus(),
                            item.getCreatedAt()
                    );
                })
                .toList();
        return new WishlistDto(wishlist.getId(), items, items.size());
    }
}
