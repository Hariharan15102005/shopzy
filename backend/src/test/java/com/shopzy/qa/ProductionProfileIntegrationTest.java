package com.shopzy.qa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopzy.auth.entity.Role;
import com.shopzy.auth.repository.PasswordResetTokenRepository;
import com.shopzy.auth.repository.RoleRepository;
import com.shopzy.catalog.entity.Product;
import com.shopzy.catalog.repository.ProductRepository;
import com.shopzy.user.entity.User;
import com.shopzy.user.repository.UserRepository;
import jakarta.mail.internet.MimeMessage;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.actuate.observability.AutoConfigureObservability;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureObservability
@ActiveProfiles("prod")
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:shopzy_prod_test;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "JWT_SECRET=shopzy-prod-profile-verification-secret-key-at-least-64-characters-long-2026",
        "JWT_COOKIE_SECURE=true",
        "MAIL_HOST=smtp.example.test",
        "MAIL_PORT=587",
        "MAIL_FROM=no-reply@shopzy.in",
        "app.rate-limit.login-max-requests=100",
        "app.rate-limit.register-max-requests=100",
        "app.rate-limit.forgot-password-max-requests=100",
        "app.rate-limit.reset-password-max-requests=100"
})
class ProductionProfileIntegrationTest {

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
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @MockitoBean
    private JavaMailSender javaMailSender;

    private String registerCustomer(String email) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Prod Tester",
                                "email", email,
                                "phone", "9876543210",
                                "password", "ProdPass@1234",
                                "confirmPassword", "ProdPass@1234"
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
            admin.setFullName("Prod Admin");
            admin.setEmail(email);
            admin.setPhone("9899900012");
            admin.setPasswordHash(passwordEncoder.encode("ProdAdminPass@123"));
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
                                "password", "ProdAdminPass@123"
                        ))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();
    }

    @Test
    void simulatedPaymentsAreRejectedInProdWhileCodSucceeds() throws Exception {
        String jwt = registerCustomer("prod.pay." + UUID.randomUUID() + "@shopzy.test");

        MvcResult addrRes = mockMvc.perform(post("/api/v1/addresses")
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Prod Buyer",
                                "phone", "9876543210",
                                "addressLine1", "100 Residency Road",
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

        Product product = productRepository.findBySlugAndActiveTrue("apple-iphone-15-128gb-black").orElseThrow();
        mockMvc.perform(post("/api/v1/cart/items")
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "productId", product.getId(),
                                "quantity", 1
                        ))))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/checkout/summary")
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("addressId", addressId))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.simulatedPaymentsEnabled").value(false))
                .andExpect(jsonPath("$.data.availablePaymentMethods[0]").value("COD"))
                .andExpect(jsonPath("$.data.availablePaymentMethods.length()").value(1));

        for (String blockedMethod : new String[]{"CARD_SIMULATED", "UPI_SIMULATED", "RAZORPAY"}) {
            mockMvc.perform(post("/api/v1/checkout/orders")
                            .header("Authorization", "Bearer " + jwt)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(Map.of(
                                    "addressId", addressId,
                                    "deliveryOption", "STANDARD",
                                    "paymentMethod", blockedMethod,
                                    "idempotencyKey", "prod-blocked-" + blockedMethod + "-" + UUID.randomUUID(),
                                    "simulateOutcome", "SUCCESS"
                            ))))
                    .andExpect(status().isBadRequest());
        }

        // COD succeeds cleanly in production
        mockMvc.perform(post("/api/v1/checkout/orders")
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "addressId", addressId,
                                "deliveryOption", "STANDARD",
                                "paymentMethod", "COD",
                                "idempotencyKey", "prod-cod-" + UUID.randomUUID()
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.data.payment.paymentMethod").value("COD"))
                .andExpect(jsonPath("$.data.payment.status").value("PENDING"));
    }

    @Test
    void passwordResetInProdSendsEmailNeverExposesCodeEnforcesCooldownAndLocksAfterFailedAttempts() throws Exception {
        String email = "prod.reset." + UUID.randomUUID() + "@shopzy.test";
        registerCustomer(email);

        // Non-existent email returns identical generic notice without exposing existence
        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", "nobody@shopzy.test"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.emailProviderConfigured").value(true))
                .andExpect(jsonPath("$.data.devResetCode").doesNotExist());

        // Real user triggers email dispatch; devResetCode must NEVER be returned in prod
        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", email))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.emailProviderConfigured").value(true))
                .andExpect(jsonPath("$.data.devResetCode").doesNotExist());

        ArgumentCaptor<SimpleMailMessage> mailCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(javaMailSender, times(1)).send(mailCaptor.capture());
        String sentBody = mailCaptor.getValue().getText();
        String extractedCode = sentBody.replaceAll("(?s).*?\\b([0-9]{6})\\b.*", "$1");
        assertThat(extractedCode).matches("^[0-9]{6}$");

        // Second immediate call hits resend cooldown -> still 200 generic, no second email sent
        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", email))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.devResetCode").doesNotExist());
        verify(javaMailSender, times(1)).send(any(SimpleMailMessage.class));

        // 5 failed attempts lock the active reset token
        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/api/v1/auth/reset-password")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(Map.of(
                                    "email", email,
                                    "resetCode", "00000" + i,
                                    "newPassword", "LockedAttempt@99",
                                    "confirmPassword", "LockedAttempt@99"
                            ))))
                    .andExpect(status().isUnauthorized());
        }

        // Even the real code is now rejected because token was locked & invalidated
        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", email,
                                "resetCode", extractedCode,
                                "newPassword", "LockedAttempt@99",
                                "confirmPassword", "LockedAttempt@99"
                        ))))
                .andExpect(status().isUnauthorized());

        User user = userRepository.findByEmailIgnoreCase(email).orElseThrow();
        assertThat(passwordResetTokenRepository.findTopByUserIdAndUsedFalseOrderByCreatedAtDesc(user.getId())).isEmpty();

        // SMTP delivery failure is handled safely without throwing 500 or leaking devResetCode
        String emailFailUser = "prod.mailfail." + UUID.randomUUID() + "@shopzy.test";
        registerCustomer(emailFailUser);
        doThrow(new MailSendException("SMTP unavailable")).when(javaMailSender).send(any(SimpleMailMessage.class));

        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", emailFailUser))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.devResetCode").doesNotExist());
    }

    @Test
    void passwordResetEndToEndInProdSucceedsIsSingleUseAndRevokesRefreshTokens() throws Exception {
        String email = "prod.e2ereset." + UUID.randomUUID() + "@shopzy.test";
        MvcResult regRes = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Prod Reset User",
                                "email", email,
                                "phone", "9876543210",
                                "password", "ProdInit@1234",
                                "confirmPassword", "ProdInit@1234"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        var refreshCookie = regRes.getResponse().getCookie("shopzy_refresh_token");
        assertThat(refreshCookie).isNotNull();

        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", email))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.devResetCode").doesNotExist());

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(javaMailSender, times(1)).send(captor.capture());
        String code = captor.getValue().getText().replaceAll("(?s).*?\\b([0-9]{6})\\b.*", "$1");

        // Reset succeeds
        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", email,
                                "resetCode", code,
                                "newPassword", "ProdNewPass@99",
                                "confirmPassword", "ProdNewPass@99"
                        ))))
                .andExpect(status().isOk());

        // Single-use: reusing the same code is rejected
        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", email,
                                "resetCode", code,
                                "newPassword", "ProdAnother@99",
                                "confirmPassword", "ProdAnother@99"
                        ))))
                .andExpect(status().isUnauthorized());

        // Old refresh token was revoked
        mockMvc.perform(post("/api/v1/auth/refresh").cookie(refreshCookie))
                .andExpect(status().isUnauthorized());

        // Login with new password succeeds
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", email,
                                "password", "ProdNewPass@99"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty());
    }

    @Test
    void apiDocsSwaggerAndSensitiveActuatorEndpointsAreSecuredInProd() throws Exception {
        String customerJwt = registerCustomer("prod.cust." + UUID.randomUUID() + "@shopzy.test");
        String adminJwt = createAdminJwt("prod.admin." + UUID.randomUUID() + "@shopzy.test");

        // Health checks remain publicly accessible
        mockMvc.perform(get("/actuator/health")).andExpect(status().isOk());
        mockMvc.perform(get("/actuator/health/readiness")).andExpect(status().isOk());

        // Swagger UI & OpenAPI docs are disabled/restricted in prod
        mockMvc.perform(get("/v3/api-docs")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/v3/api-docs").header("Authorization", "Bearer " + customerJwt))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/swagger-ui.html")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/v3/api-docs").header("Authorization", "Bearer " + adminJwt))
                .andExpect(status().isNotFound());

        // /actuator/info restricted
        mockMvc.perform(get("/actuator/info")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/actuator/info").header("Authorization", "Bearer " + customerJwt))
                .andExpect(status().isForbidden());

        // /actuator/prometheus blocked when forwarded from public client IP without ADMIN role
        mockMvc.perform(get("/actuator/prometheus")
                        .header("X-Forwarded-For", "203.0.113.50"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/actuator/prometheus")
                        .header("X-Forwarded-For", "203.0.113.50")
                        .header("Authorization", "Bearer " + customerJwt))
                .andExpect(status().isForbidden());

        // Authorized private scraper (non-forwarded local/private IP) or ADMIN succeeds
        mockMvc.perform(get("/actuator/prometheus"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/actuator/prometheus")
                        .header("X-Forwarded-For", "203.0.113.50")
                        .header("Authorization", "Bearer " + adminJwt))
                .andExpect(status().isOk());
    }
}
