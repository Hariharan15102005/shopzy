package com.shopzy.qa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopzy.auth.entity.Role;
import com.shopzy.auth.repository.RoleRepository;
import com.shopzy.catalog.entity.Product;
import com.shopzy.catalog.repository.ProductRepository;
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
class StorePricingSettingsIntegrationTest {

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

    private String registerCustomer(String email) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Settings Buyer",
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

    private String createAdminJwt(String email) throws Exception {
        if (userRepository.findByEmailIgnoreCase(email).isEmpty()) {
            Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElseThrow();
            User admin = new User();
            admin.setFullName("Settings Admin");
            admin.setEmail(email);
            admin.setPhone("9899900013");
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
    void storeSettingsUpdateAppliesToNewCartAndCheckoutWithoutMutatingExistingOrderInvoices() throws Exception {
        String buyerJwt = registerCustomer("settings.buyer." + UUID.randomUUID() + "@shopzy.test");
        String adminJwt = createAdminJwt("settings.admin." + UUID.randomUUID() + "@shopzy.test");

        MvcResult addrRes = mockMvc.perform(post("/api/v1/addresses")
                        .header("Authorization", "Bearer " + buyerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Settings Buyer",
                                "phone", "9876543210",
                                "addressLine1", "10 Residency Road",
                                "city", "Bengaluru",
                                "state", "Karnataka",
                                "postalCode", "560025",
                                "addressType", "HOME",
                                "isDefault", true
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        long addressId = objectMapper.readTree(addrRes.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // Pick a product under ₹1,000 (or any active product <= 999)
        Product affordable = productRepository.findAll().stream()
                .filter(p -> Boolean.TRUE.equals(p.getActive())
                        && p.getStockQuantity() > 5
                        && p.getPrice().compareTo(new BigDecimal("600.00")) >= 0
                        && p.getPrice().compareTo(new BigDecimal("950.00")) <= 0)
                .findFirst()
                .orElseThrow();

        // 1. Place first order under default 18% GST and 499 free shipping threshold
        mockMvc.perform(post("/api/v1/cart/items")
                        .header("Authorization", "Bearer " + buyerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "productId", affordable.getId(),
                                "quantity", 1
                        ))))
                .andExpect(status().isOk());

        MvcResult firstOrderRes = mockMvc.perform(post("/api/v1/checkout/orders")
                        .header("Authorization", "Bearer " + buyerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "addressId", addressId,
                                "deliveryOption", "STANDARD",
                                "paymentMethod", "COD",
                                "idempotencyKey", "ord1-" + UUID.randomUUID()
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String firstOrderRef = objectMapper.readTree(firstOrderRes.getResponse().getContentAsString())
                .path("data").path("orderReference").asText();

        try {
            // 2. Update store settings: 12% GST, 1000 free threshold, 75 standard shipping
            mockMvc.perform(put("/api/v1/admin/settings")
                            .header("Authorization", "Bearer " + adminJwt)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(Map.of("settings", List.of(
                                    Map.of("settingKey", "tax.gst_rate_percent", "settingValue", "12.00"),
                                    Map.of("settingKey", "shipping.free_threshold_inr", "settingValue", "1000.00"),
                                    Map.of("settingKey", "shipping.standard_fee_inr", "settingValue", "75.00")
                            )))))
                    .andExpect(status().isOk());

            // 3. Add same affordable item to cart -> cart & checkout reflect 75 shipping, 1000 threshold, 12% GST
            mockMvc.perform(post("/api/v1/cart/items")
                            .header("Authorization", "Bearer " + buyerJwt)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(Map.of(
                                    "productId", affordable.getId(),
                                    "quantity", 1
                            ))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.freeShippingThreshold").value(1000.00))
                    .andExpect(jsonPath("$.data.shippingEstimate").value(75.00));

            mockMvc.perform(post("/api/v1/checkout/summary")
                            .header("Authorization", "Bearer " + buyerJwt)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(Map.of(
                                    "addressId", addressId,
                                    "deliveryOption", "STANDARD"
                            ))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.taxRatePercent").value(12.00))
                    .andExpect(jsonPath("$.data.shippingFee").value(75.00));

            MvcResult secondOrderRes = mockMvc.perform(post("/api/v1/checkout/orders")
                            .header("Authorization", "Bearer " + buyerJwt)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(Map.of(
                                    "addressId", addressId,
                                    "deliveryOption", "STANDARD",
                                    "paymentMethod", "COD",
                                    "idempotencyKey", "ord2-" + UUID.randomUUID()
                            ))))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.data.shippingFee").value(75.00))
                    .andReturn();
            String secondOrderRef = objectMapper.readTree(secondOrderRes.getResponse().getContentAsString())
                    .path("data").path("orderReference").asText();

            // 4. First order detail & invoice preserve historical 18.00% GST & 0.00 shipping; second has 12.00% & 75.00
            mockMvc.perform(get("/api/v1/orders/" + firstOrderRef)
                            .header("Authorization", "Bearer " + buyerJwt))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.taxRatePercent").value(18.00))
                    .andExpect(jsonPath("$.data.shippingFee").value(0.00));

            mockMvc.perform(get("/api/v1/orders/" + firstOrderRef + "/invoice")
                            .header("Authorization", "Bearer " + buyerJwt))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.taxRatePercent").value(18.00))
                    .andExpect(jsonPath("$.data.shippingFee").value(0.00));

            mockMvc.perform(get("/api/v1/orders/" + secondOrderRef)
                            .header("Authorization", "Bearer " + buyerJwt))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.taxRatePercent").value(12.00))
                    .andExpect(jsonPath("$.data.shippingFee").value(75.00));

            mockMvc.perform(get("/api/v1/orders/" + secondOrderRef + "/invoice")
                            .header("Authorization", "Bearer " + buyerJwt))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.taxRatePercent").value(12.00))
                    .andExpect(jsonPath("$.data.shippingFee").value(75.00));

            assertThat(firstOrderRef).isNotEqualTo(secondOrderRef);
        } finally {
            // Restore defaults so shared H2 context stays clean
            mockMvc.perform(put("/api/v1/admin/settings")
                    .header("Authorization", "Bearer " + adminJwt)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(Map.of("settings", List.of(
                            Map.of("settingKey", "tax.gst_rate_percent", "settingValue", "18.00"),
                            Map.of("settingKey", "shipping.free_threshold_inr", "settingValue", "499.00"),
                            Map.of("settingKey", "shipping.standard_fee_inr", "settingValue", "49.00")
                    )))));
        }
    }
}
