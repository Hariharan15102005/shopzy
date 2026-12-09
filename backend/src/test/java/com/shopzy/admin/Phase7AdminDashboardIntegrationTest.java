package com.shopzy.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopzy.auth.entity.Role;
import com.shopzy.auth.repository.RoleRepository;
import com.shopzy.catalog.entity.Product;
import com.shopzy.catalog.repository.ProductRepository;
import com.shopzy.review.entity.ProductReview;
import com.shopzy.review.entity.ReviewModerationStatus;
import com.shopzy.review.repository.ProductReviewRepository;
import com.shopzy.user.entity.User;
import com.shopzy.user.repository.UserRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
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
class Phase7AdminDashboardIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductReviewRepository reviewRepository;

    private String registerCustomerJwt(String email) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Customer " + email,
                                "email", email,
                                "phone", "9876543211",
                                "password", "ShopzyPass@123",
                                "confirmPassword", "ShopzyPass@123"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();
    }

    private String ensureAdminAndLogin(String email) throws Exception {
        if (userRepository.findByEmailIgnoreCase(email).isEmpty()) {
            Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElseThrow();
            User admin = new User();
            admin.setFullName("Platform Admin");
            admin.setEmail(email);
            admin.setPhone("9899988800");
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
    void unauthorizedAndCustomerUsersAreBlockedFromAllAdminApis() throws Exception {
        String customerJwt = registerCustomerJwt("rbac.customer." + UUID.randomUUID() + "@shopzy.test");

        List<String> protectedGetPaths = List.of(
                "/api/v1/admin/dashboard",
                "/api/v1/admin/products",
                "/api/v1/admin/categories",
                "/api/v1/admin/brands",
                "/api/v1/admin/inventory",
                "/api/v1/admin/orders",
                "/api/v1/admin/customers",
                "/api/v1/admin/reviews",
                "/api/v1/admin/coupons",
                "/api/v1/admin/promotions",
                "/api/v1/admin/returns",
                "/api/v1/admin/refunds",
                "/api/v1/admin/reports",
                "/api/v1/admin/reports/orders/export",
                "/api/v1/admin/analytics",
                "/api/v1/admin/settings",
                "/api/v1/admin/audit-logs"
        );

        for (String path : protectedGetPaths) {
            mockMvc.perform(get(path))
                    .andExpect(status().isUnauthorized());
            mockMvc.perform(get(path).header("Authorization", "Bearer " + customerJwt))
                    .andExpect(status().isForbidden());
        }

        // Verify mutating admin endpoints are also strictly rejected for ROLE_CUSTOMER
        mockMvc.perform(post("/api/v1/admin/products")
                        .header("Authorization", "Bearer " + customerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/v1/admin/settings")
                        .header("Authorization", "Bearer " + customerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"settings\":[]}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminDashboardCatalogMarketingOperationsSettingsAndAuditLogsWorkEndToEnd() throws Exception {
        String adminEmail = "phase7.admin." + UUID.randomUUID() + "@shopzy.test";
        String adminJwt = ensureAdminAndLogin(adminEmail);

        String customerEmail = "phase7.customer." + UUID.randomUUID() + "@shopzy.test";
        String customerJwt = registerCustomerJwt(customerEmail);
        User customer = userRepository.findByEmailIgnoreCase(customerEmail).orElseThrow();
        User adminUser = userRepository.findByEmailIgnoreCase(adminEmail).orElseThrow();

        // 1. Dashboard, Analytics, Reports & CSV Export
        mockMvc.perform(get("/api/v1/admin/dashboard")
                        .header("Authorization", "Bearer " + adminJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalProducts").isNumber())
                .andExpect(jsonPath("$.data.bestSellingProducts").isArray())
                .andExpect(jsonPath("$.data.lowStockProducts").isArray())
                .andExpect(jsonPath("$.data.categoryPerformance").isArray());

        mockMvc.perform(get("/api/v1/admin/analytics")
                        .header("Authorization", "Bearer " + adminJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.ordersByStatus").exists());

        mockMvc.perform(get("/api/v1/admin/reports")
                        .header("Authorization", "Bearer " + adminJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.inventoryValuation").isNumber());

        MvcResult csvRes = mockMvc.perform(get("/api/v1/admin/reports/orders/export")
                        .header("Authorization", "Bearer " + adminJwt))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("shopzy-orders-report.csv")))
                .andExpect(content().contentTypeCompatibleWith("text/csv"))
                .andReturn();
        assertThat(csvRes.getResponse().getContentAsString()).contains("OrderReference,CustomerEmail,Status");

        // 2. Category, Brand & Product CRUD + Soft-Delete
        MvcResult catRes = mockMvc.perform(post("/api/v1/admin/categories")
                        .header("Authorization", "Bearer " + adminJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Smart Drones " + UUID.randomUUID().toString().substring(0, 5),
                                "slug", "smart-drones-" + UUID.randomUUID().toString().substring(0, 6),
                                "description", "Aerial cameras and quadcopters",
                                "displayOrder", 15,
                                "active", true
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        long catId = objectMapper.readTree(catRes.getResponse().getContentAsString()).path("data").path("id").asLong();

        MvcResult brandRes = mockMvc.perform(post("/api/v1/admin/brands")
                        .header("Authorization", "Bearer " + adminJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "AeroTech " + UUID.randomUUID().toString().substring(0, 5),
                                "slug", "aerotech-" + UUID.randomUUID().toString().substring(0, 6),
                                "tagline", "Precision flight",
                                "active", true
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        long brandId = objectMapper.readTree(brandRes.getResponse().getContentAsString()).path("data").path("id").asLong();

        String prodSlug = "skyview-mini-drone-" + UUID.randomUUID().toString().substring(0, 6);
        MvcResult prodRes = mockMvc.perform(post("/api/v1/admin/products")
                        .header("Authorization", "Bearer " + adminJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.ofEntries(
                                Map.entry("sku", "DRN-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase()),
                                Map.entry("name", "SkyView Mini 4K Drone"),
                                Map.entry("slug", prodSlug),
                                Map.entry("brandId", brandId),
                                Map.entry("categoryId", catId),
                                Map.entry("shortDescription", "Foldable 4K HDR camera drone"),
                                Map.entry("description", "Lightweight 249g foldable drone with 3-axis gimbal."),
                                Map.entry("price", new BigDecimal("24999.00")),
                                Map.entry("originalPrice", new BigDecimal("29999.00")),
                                Map.entry("stockQuantity", 18),
                                Map.entry("primaryImageUrl", "https://images.unsplash.com/photo-1508614589041-895b88991e3e?w=600"),
                                Map.entry("active", true)
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.stockQuantity").value(18))
                .andReturn();
        long productId = objectMapper.readTree(prodRes.getResponse().getContentAsString()).path("data").path("id").asLong();

        mockMvc.perform(post("/api/v1/admin/inventory/" + productId + "/adjust")
                        .header("Authorization", "Bearer " + adminJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "delta", 5,
                                "lowStockThreshold", 8,
                                "notes", "Initial warehouse restock"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.availableStock").value(23));

        mockMvc.perform(delete("/api/v1/admin/products/" + productId)
                        .header("Authorization", "Bearer " + adminJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.active").value(false));

        // Deactivate synthetic top-level test category so catalog integration count remains 8
        mockMvc.perform(put("/api/v1/admin/categories/" + catId)
                        .header("Authorization", "Bearer " + adminJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Smart Drones Archived",
                                "slug", "smart-drones-archived-" + UUID.randomUUID().toString().substring(0, 6),
                                "active", false
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.active").value(false));

        // 3. Customer management & self-lockout protection
        mockMvc.perform(patch("/api/v1/admin/customers/" + customer.getId() + "/status")
                        .header("Authorization", "Bearer " + adminJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"enabled\":false,\"accountLocked\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.enabled").value(false))
                .andExpect(jsonPath("$.data.accountLocked").value(true));

        mockMvc.perform(patch("/api/v1/admin/customers/" + adminUser.getId() + "/status")
                        .header("Authorization", "Bearer " + adminJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"enabled\":false,\"accountLocked\":true}"))
                .andExpect(status().is4xxClientError());

        // 4. Review moderation
        Product existingProduct = productRepository.findBySlugAndActiveTrue("apple-iphone-15-128gb-black").orElseThrow();
        ProductReview review = new ProductReview();
        review.setProduct(existingProduct);
        review.setUser(customer);
        review.setReviewerName(customer.getFullName());
        review.setRating(5);
        review.setTitle("Verified admin moderation test review");
        review.setComment("Smooth setup and great battery.");
        review.setModerationStatus(ReviewModerationStatus.PENDING);
        review = reviewRepository.save(review);

        mockMvc.perform(patch("/api/v1/admin/reviews/" + review.getId() + "/moderate")
                        .header("Authorization", "Bearer " + adminJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"APPROVED\",\"moderationNotes\":\"Verified genuine review\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.moderationStatus").value("APPROVED"));

        // 5. Coupons & Promotions
        String promoCode = "P7SAVE" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        MvcResult couponRes = mockMvc.perform(post("/api/v1/admin/coupons")
                        .header("Authorization", "Bearer " + adminJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "code", promoCode,
                                "title", "Phase 7 Special",
                                "discountType", "PERCENTAGE",
                                "discountValue", 15,
                                "minPurchaseAmount", 500,
                                "active", true
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        long couponId = objectMapper.readTree(couponRes.getResponse().getContentAsString()).path("data").path("id").asLong();

        mockMvc.perform(patch("/api/v1/admin/coupons/" + couponId + "/toggle")
                        .header("Authorization", "Bearer " + adminJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.active").value(false));

        MvcResult promotionRes = mockMvc.perform(post("/api/v1/admin/promotions")
                        .header("Authorization", "Bearer " + adminJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Admin Mega Campaign",
                                "code", "MEGA" + UUID.randomUUID().toString().substring(0, 4).toUpperCase(),
                                "bannerTitle", "20% Off Everything",
                                "discountPercent", 20,
                                "active", true
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        long promotionId = objectMapper.readTree(promotionRes.getResponse().getContentAsString()).path("data").path("id").asLong();

        mockMvc.perform(patch("/api/v1/admin/promotions/" + promotionId + "/toggle")
                        .header("Authorization", "Bearer " + adminJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.active").value(false));

        // 6. Store settings batch update & Audit Logs check
        mockMvc.perform(put("/api/v1/admin/settings")
                        .header("Authorization", "Bearer " + adminJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "settings", List.of(
                                        Map.of("settingKey", "store.tagline", "settingValue", "Curated Quality Delivered Fast.")
                                )
                        ))))
                .andExpect(status().isOk());

        // 7. Return & Refund workflow driven through admin API
        // Re-enable customer first so checkout proceeds cleanly
        mockMvc.perform(patch("/api/v1/admin/customers/" + customer.getId() + "/status")
                        .header("Authorization", "Bearer " + adminJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"enabled\":true,\"accountLocked\":false}"))
                .andExpect(status().isOk());

        MvcResult addrRes = mockMvc.perform(post("/api/v1/addresses")
                        .header("Authorization", "Bearer " + customerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Buyer Returns",
                                "phone", "9876543211",
                                "addressLine1", "12 MG Road",
                                "city", "Bengaluru",
                                "state", "Karnataka",
                                "postalCode", "560001",
                                "addressType", "HOME",
                                "isDefault", true
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        long addrId = objectMapper.readTree(addrRes.getResponse().getContentAsString()).path("data").path("id").asLong();

        mockMvc.perform(post("/api/v1/cart/items")
                        .header("Authorization", "Bearer " + customerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "productId", existingProduct.getId(),
                                "quantity", 1
                        ))))
                .andExpect(status().isOk());

        MvcResult orderRes = mockMvc.perform(post("/api/v1/checkout/orders")
                        .header("Authorization", "Bearer " + customerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "addressId", addrId,
                                "deliveryOption", "STANDARD",
                                "paymentMethod", "UPI_SIMULATED",
                                "simulateOutcome", "SUCCESS",
                                "idempotencyKey", "p7-idem-" + UUID.randomUUID()
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode orderData = objectMapper.readTree(orderRes.getResponse().getContentAsString()).path("data");
        String orderRef = orderData.path("orderReference").asText();

        for (String nextStatus : List.of("PROCESSING", "SHIPPED", "OUT_FOR_DELIVERY", "DELIVERED")) {
            mockMvc.perform(patch("/api/v1/admin/orders/" + orderRef + "/status")
                            .header("Authorization", "Bearer " + adminJwt)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(Map.of("nextStatus", nextStatus))))
                    .andExpect(status().isOk());
        }

        MvcResult returnReqRes = mockMvc.perform(post("/api/v1/orders/" + orderRef + "/return")
                        .header("Authorization", "Bearer " + customerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"Changed mind\",\"comments\":\"Unopened box\"}"))
                .andExpect(status().isOk())
                .andReturn();
        String returnRef = objectMapper.readTree(returnReqRes.getResponse().getContentAsString())
                .path("data").path("returnRequest").path("returnReference").asText();

        mockMvc.perform(patch("/api/v1/admin/returns/" + returnRef + "/process")
                        .header("Authorization", "Bearer " + adminJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"APPROVED\",\"notes\":\"Pickup scheduled\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("APPROVED"));

        mockMvc.perform(patch("/api/v1/admin/returns/" + returnRef + "/process")
                        .header("Authorization", "Bearer " + adminJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"COMPLETED\",\"notes\":\"Inspected & restocked\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("COMPLETED"));

        mockMvc.perform(post("/api/v1/admin/refunds/" + orderRef + "/issue")
                        .header("Authorization", "Bearer " + adminJwt)
                        .param("notes", "Full UPI refund processed"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/admin/refunds")
                        .header("Authorization", "Bearer " + adminJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].orderReference").isNotEmpty());

        mockMvc.perform(get("/api/v1/admin/audit-logs")
                        .header("Authorization", "Bearer " + adminJwt)
                        .param("q", adminEmail))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(org.hamcrest.Matchers.greaterThanOrEqualTo(5)));
    }
}
