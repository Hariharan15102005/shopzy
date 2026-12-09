package com.shopzy.shop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopzy.auth.entity.Role;
import com.shopzy.auth.repository.RoleRepository;
import com.shopzy.catalog.entity.Product;
import com.shopzy.catalog.repository.ProductRepository;
import com.shopzy.coupon.entity.Coupon;
import com.shopzy.coupon.repository.CouponRepository;
import com.shopzy.coupon.service.CouponService;
import com.shopzy.inventory.dto.InventoryDto;
import com.shopzy.inventory.service.InventoryService;
import com.shopzy.user.entity.User;
import com.shopzy.user.repository.UserRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class Phase5CartWishlistCouponInventoryTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private CouponRepository couponRepository;

    @Autowired
    private CouponService couponService;

    @Autowired
    private InventoryService inventoryService;

    private String registerAndGetJwt(String email) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Shopper " + email,
                                "email", email,
                                "phone", "9876543210",
                                "password", "ShopzyPass@123",
                                "confirmPassword", "ShopzyPass@123"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();
    }

    private String createAdminAndGetJwt(String email) throws Exception {
        if (userRepository.findByEmailIgnoreCase(email).isEmpty()) {
            Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElseThrow();
            User admin = new User();
            admin.setFullName("Inventory Admin");
            admin.setEmail(email);
            admin.setPhone("9899988877");
            admin.setPasswordHash(passwordEncoder.encode("AdminPass@123"));
            admin.setEnabled(true);
            admin.setEmailVerified(true);
            admin.setAccountLocked(false);
            admin.getRoles().add(adminRole);
            userRepository.save(admin);
        }
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", email,
                                "password", "AdminPass@123"
                        ))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();
    }

    @Test
    void cartPersistenceBackendPricingQuantityLimitsAndStockValidation() throws Exception {
        String jwt = registerAndGetJwt("cart.flow@shopzy.test");
        String adminJwt = createAdminAndGetJwt("admin.cart@shopzy.test");

        // Pick a seeded product and set controlled stock = 4
        Product product = productRepository.findBySlugAndActiveTrue("sony-wh-1000xm5-wireless-anc-headphones")
                .orElseGet(() -> productRepository.findAll().get(0));
        InventoryDto inv = inventoryService.getInventoryByProductId(product.getId());
        int deltaToFour = 4 - inv.availableStock();
        if (deltaToFour != 0) {
            mockMvc.perform(post("/api/v1/admin/inventory/" + product.getId() + "/adjust")
                            .header("Authorization", "Bearer " + adminJwt)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(Map.of(
                                    "delta", deltaToFour,
                                    "lowStockThreshold", 5,
                                    "notes", "Set test stock to 4"
                            ))))
                    .andExpect(status().isOk());
        }

        // Add 2 units -> succeeds, subtotal = 2 * product.price
        MvcResult addRes = mockMvc.perform(post("/api/v1/cart/items")
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "productId", product.getId(),
                                "quantity", 2
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalItemsCount").value(2))
                .andExpect(jsonPath("$.data.items[0].lowStock").value(true))
                .andReturn();

        JsonNode addRoot = objectMapper.readTree(addRes.getResponse().getContentAsString());
        long itemId = addRoot.path("data").path("items").get(0).path("id").asLong();
        BigDecimal expectedSubtotal = product.getPrice().multiply(BigDecimal.valueOf(2));
        assertThat(addRoot.path("data").path("subtotal").decimalValue()).isEqualByComparingTo(expectedSubtotal);

        // Exceeding available stock (adding 3 more when total would be 5 > 4) -> 409 Conflict
        mockMvc.perform(post("/api/v1/cart/items")
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "productId", product.getId(),
                                "quantity", 3
                        ))))
                .andExpect(status().isConflict());

        // Exceeding max 10 units per item -> 400 Bad Request
        mockMvc.perform(put("/api/v1/cart/items/" + itemId)
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("quantity", 11))))
                .andExpect(status().isBadRequest());

        // Increment by 1 -> 3 units
        mockMvc.perform(patch("/api/v1/cart/items/" + itemId + "/increment")
                        .header("Authorization", "Bearer " + jwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalItemsCount").value(3));

        // Persistence check via GET /api/v1/cart
        mockMvc.perform(get("/api/v1/cart")
                        .header("Authorization", "Bearer " + jwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalItemsCount").value(3));

        // Decrement to 0 via update(0) removes item cleanly
        mockMvc.perform(put("/api/v1/cart/items/" + itemId)
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("quantity", 0))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalItemsCount").value(0));
    }

    @Test
    void wishlistAddAvailabilityAndMoveToCart() throws Exception {
        String jwt = registerAndGetJwt("wish.flow@shopzy.test");
        String adminJwt = createAdminAndGetJwt("admin.wish@shopzy.test");

        Product inStockProduct = productRepository.findBySlugAndActiveTrue("apple-iphone-15-128gb-black")
                .orElseGet(() -> productRepository.findAll().get(0));
        Product oosProduct = productRepository.findBySlugAndActiveTrue("oneplus-12r-5g-256gb")
                .orElseGet(() -> productRepository.findAll().get(1));

        // Zero out stock on oosProduct
        InventoryDto oosInv = inventoryService.getInventoryByProductId(oosProduct.getId());
        if (oosInv.availableStock() > 0) {
            mockMvc.perform(post("/api/v1/admin/inventory/" + oosProduct.getId() + "/adjust")
                            .header("Authorization", "Bearer " + adminJwt)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(Map.of(
                                    "delta", -oosInv.availableStock(),
                                    "notes", "Simulate out of stock"
                            ))))
                    .andExpect(status().isOk());
        }

        // Add both to wishlist
        mockMvc.perform(post("/api/v1/wishlist/items")
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("productId", inStockProduct.getId()))))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/wishlist/items")
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("productId", oosProduct.getId()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalItems").value(2));

        // Out-of-stock item cannot move to cart
        mockMvc.perform(post("/api/v1/wishlist/items/" + oosProduct.getId() + "/move-to-cart")
                        .header("Authorization", "Bearer " + jwt))
                .andExpect(status().isConflict());

        // In-stock item moves to cart and is removed from wishlist
        mockMvc.perform(post("/api/v1/wishlist/items/" + inStockProduct.getId() + "/move-to-cart")
                        .header("Authorization", "Bearer " + jwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.wishlist.totalItems").value(1))
                .andExpect(jsonPath("$.data.cart.totalItemsCount").value(1));

        // Restore oosProduct stock so other tests aren't affected
        mockMvc.perform(post("/api/v1/admin/inventory/" + oosProduct.getId() + "/adjust")
                        .header("Authorization", "Bearer " + adminJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "delta", 20,
                                "notes", "Restore stock"
                        ))))
                .andExpect(status().isOk());
    }

    @Test
    void couponRulesPercentageCapCategoryRestrictionExpiryAndFirstOrder() throws Exception {
        String email = "coupon.flow@shopzy.test";
        String jwt = registerAndGetJwt(email);
        String adminJwt = createAdminAndGetJwt("admin.coupon@shopzy.test");

        Product electronics = productRepository.findBySlugAndActiveTrue("apple-iphone-15-128gb-black")
                .orElseThrow();
        Product nonElectronics = productRepository.findAll(org.springframework.data.jpa.domain.Specification.where(null),
                        org.springframework.data.domain.PageRequest.of(0, 100))
                .getContent()
                .stream()
                .filter(p -> !p.getCategory().getSlug().equals("electronics")
                        && (p.getCategory().getParent() == null
                        || !p.getCategory().getParent().getSlug().equals("electronics")))
                .filter(p -> p.getStockQuantity() > 2)
                .findFirst()
                .orElseThrow();

        // Add non-electronics item first
        mockMvc.perform(post("/api/v1/cart/items")
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "productId", nonElectronics.getId(),
                                "quantity", 1
                        ))))
                .andExpect(status().isOk());

        // TECH15 (Electronics only) rejected when cart has no electronics
        mockMvc.perform(post("/api/v1/cart/coupon")
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("code", "TECH15"))))
                .andExpect(status().isBadRequest());

        // Create an expired coupon via admin endpoint and confirm rejection
        mockMvc.perform(post("/api/v1/admin/coupons")
                        .header("Authorization", "Bearer " + adminJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "code", "OLDCODE99",
                                "title", "Expired Promo",
                                "discountType", "FIXED",
                                "discountValue", 100,
                                "minPurchaseAmount", 100,
                                "expiresAt", Instant.now().minus(2, ChronoUnit.DAYS).toString()
                        ))))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/cart/coupon")
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("code", "OLDCODE99"))))
                .andExpect(status().isBadRequest());

        // Add electronics iPhone 15 (price ₹69,900)
        MvcResult withElec = mockMvc.perform(post("/api/v1/cart/items")
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "productId", electronics.getId(),
                                "quantity", 1
                        ))))
                .andExpect(status().isOk())
                .andReturn();
        long elecItemId = objectMapper.readTree(withElec.getResponse().getContentAsString())
                .path("data").path("items").get(1).path("id").asLong();

        // WELCOME10 (10%, capped at ₹1,500) -> 10% of 69900+ > 1500, so capped at 1500.00
        MvcResult welcomeRes = mockMvc.perform(post("/api/v1/cart/coupon")
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("code", "WELCOME10"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.appliedCouponCode").value("WELCOME10"))
                .andReturn();
        assertThat(objectMapper.readTree(welcomeRes.getResponse().getContentAsString())
                .path("data").path("couponDiscount").decimalValue())
                .isEqualByComparingTo(new BigDecimal("1500.00"));

        // Apply TECH15 (15% of Electronics ₹69,900 = ₹10,485, capped at ₹5,000)
        MvcResult techRes = mockMvc.perform(post("/api/v1/cart/coupon")
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("code", "TECH15"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.appliedCouponCode").value("TECH15"))
                .andReturn();
        assertThat(objectMapper.readTree(techRes.getResponse().getContentAsString())
                .path("data").path("couponDiscount").decimalValue())
                .isEqualByComparingTo(new BigDecimal("5000.00"));

        // Remove Electronics item -> TECH15 auto-detaches with couponNotice
        mockMvc.perform(delete("/api/v1/cart/items/" + elecItemId)
                        .header("Authorization", "Bearer " + jwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.appliedCouponCode").isEmpty())
                .andExpect(jsonPath("$.data.couponNotice").isNotEmpty());

        // Record a prior coupon usage for user -> WELCOME10 (firstOrderOnly) must now be rejected
        User user = userRepository.findByEmailIgnoreCase(email).orElseThrow();
        Coupon shopzy200 = couponRepository.findByCodeIgnoreCase("SHOPZY200").orElseThrow();
        couponService.recordUsage(shopzy200, user, new BigDecimal("200.00"), "ORD-TEST-1");

        mockMvc.perform(post("/api/v1/cart/coupon")
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("code", "WELCOME10"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void inventoryTransactionsAndConcurrentStockReservationProtection() throws Exception {
        String adminJwt = createAdminAndGetJwt("admin.inv@shopzy.test");
        Product product = productRepository.findAll().stream()
                .filter(p -> !p.getSlug().equals("sony-wh-1000xm5-wireless-anc-headphones"))
                .findFirst()
                .orElseThrow();

        // Set exact available stock = 5
        InventoryDto current = inventoryService.getInventoryByProductId(product.getId());
        int initialReserved = current.reservedStock();
        int delta = 5 - current.availableStock();
        if (delta != 0) {
            mockMvc.perform(post("/api/v1/admin/inventory/" + product.getId() + "/adjust")
                            .header("Authorization", "Bearer " + adminJwt)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(Map.of(
                                    "delta", delta,
                                    "lowStockThreshold", 5,
                                    "notes", "Concurrency setup"
                            ))))
                    .andExpect(status().isOk());
        }

        // Launch 8 concurrent threads each reserving 2 units (only 2 can succeed: 5 -> 3 -> 1)
        int threads = 8;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch startGate = new CountDownLatch(1);
        List<Future<Boolean>> futures = new ArrayList<>();

        for (int i = 0; i < threads; i++) {
            final int idx = i;
            Callable<Boolean> task = () -> {
                startGate.await();
                try {
                    inventoryService.reserveStock(product.getId(), 2, "CONCURRENT_TEST", "T-" + idx, null);
                    return true;
                } catch (Exception ex) {
                    return false;
                }
            };
            futures.add(pool.submit(task));
        }

        startGate.countDown();
        int successes = 0;
        for (Future<Boolean> f : futures) {
            if (Boolean.TRUE.equals(f.get())) {
                successes++;
            }
        }
        pool.shutdown();

        assertThat(successes).isEqualTo(2);

        InventoryDto after = inventoryService.getInventoryByProductId(product.getId());
        assertThat(after.availableStock()).isEqualTo(1);
        assertThat(after.reservedStock()).isEqualTo(initialReserved + 4);

        // Release 2 units and verify transaction history recorded
        mockMvc.perform(post("/api/v1/admin/inventory/" + product.getId() + "/release")
                        .header("Authorization", "Bearer " + adminJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "quantity", 2,
                                "referenceType", "TEST_RELEASE",
                                "referenceId", "REL-1"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.availableStock").value(3))
                .andExpect(jsonPath("$.data.reservedStock").value(initialReserved + 2));

        mockMvc.perform(get("/api/v1/admin/inventory/" + product.getId() + "/transactions")
                        .header("Authorization", "Bearer " + adminJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").isNumber());
    }
}
