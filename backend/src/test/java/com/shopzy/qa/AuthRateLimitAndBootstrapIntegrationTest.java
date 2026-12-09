package com.shopzy.qa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopzy.admin.bootstrap.AdminBootstrapRunner;
import com.shopzy.admin.repository.AuditLogRepository;
import com.shopzy.user.entity.User;
import com.shopzy.user.repository.UserRepository;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:shopzy_rl_boot_test;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE",
        "app.rate-limit.enabled=true",
        "app.rate-limit.window-seconds=60",
        "app.rate-limit.login-max-requests=3",
        "app.rate-limit.register-max-requests=2",
        "app.rate-limit.forgot-password-max-requests=2",
        "app.rate-limit.reset-password-max-requests=2",
        "app.rate-limit.refresh-max-requests=2",
        "app.admin.bootstrap.enabled=true",
        "app.admin.bootstrap.email=bootstrap.admin@shopzy.test",
        "app.admin.bootstrap.password=BootstrapAdmin@2026!"
})
class AuthRateLimitAndBootstrapIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private AdminBootstrapRunner adminBootstrapRunner;

    @Test
    void authRateLimiterEnforces429AndIgnoresSpoofedForwardedHeadersFromUntrustedPeers() throws Exception {
        String payload = objectMapper.writeValueAsString(Map.of(
                "email", "nonexistent@shopzy.test",
                "password", "WrongPassword@1"
        ));

        // Direct connection from untrusted remote IP 198.51.100.10: 3 requests allowed, 4th blocked even if XFF spoofed
        for (int i = 0; i < 3; i++) {
            int attempt = i;
            mockMvc.perform(post("/api/v1/auth/login")
                            .with(req -> {
                                req.setRemoteAddr("198.51.100.10");
                                return req;
                            })
                            .header("X-Forwarded-For", "192.0.2." + (100 + attempt))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(payload))
                    .andExpect(status().isUnauthorized());
        }

        mockMvc.perform(post("/api/v1/auth/login")
                        .with(req -> {
                            req.setRemoteAddr("198.51.100.10");
                            return req;
                        })
                        .header("X-Forwarded-For", "192.0.2.250")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"))
                .andExpect(jsonPath("$.status").value(429));

        // Requests arriving through trusted Nginx proxy (127.0.0.1) are isolated by X-Real-IP
        for (int i = 0; i < 2; i++) {
            mockMvc.perform(post("/api/v1/auth/forgot-password")
                            .with(req -> {
                                req.setRemoteAddr("127.0.0.1");
                                return req;
                            })
                            .header("X-Real-IP", "203.0.113.88")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(Map.of("email", "nobody@shopzy.test"))))
                    .andExpect(status().isOk());
        }

        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .with(req -> {
                            req.setRemoteAddr("127.0.0.1");
                            return req;
                        })
                        .header("X-Real-IP", "203.0.113.88")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", "nobody@shopzy.test"))))
                .andExpect(status().isTooManyRequests());

        // Normal customer requests from a different client IP still succeed
        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .with(req -> {
                            req.setRemoteAddr("127.0.0.1");
                            return req;
                        })
                        .header("X-Real-IP", "203.0.113.89")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", "nobody@shopzy.test"))))
                .andExpect(status().isOk());

        // /register, /reset-password, and /refresh are also rate-limited per client IP
        for (int i = 0; i < 2; i++) {
            mockMvc.perform(post("/api/v1/auth/register")
                            .header("X-Real-IP", "203.0.113.90")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isBadRequest());
        }
        mockMvc.perform(post("/api/v1/auth/register")
                        .header("X-Real-IP", "203.0.113.90")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isTooManyRequests());

        for (int i = 0; i < 2; i++) {
            mockMvc.perform(post("/api/v1/auth/reset-password")
                            .header("X-Real-IP", "203.0.113.91")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isBadRequest());
        }
        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .header("X-Real-IP", "203.0.113.91")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isTooManyRequests());

        for (int i = 0; i < 2; i++) {
            mockMvc.perform(post("/api/v1/auth/refresh")
                            .header("X-Real-IP", "203.0.113.92"))
                    .andExpect(status().isUnauthorized());
        }
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .header("X-Real-IP", "203.0.113.92"))
                .andExpect(status().isTooManyRequests());
    }

    @Test
    void controlledAdminBootstrapProvisionsOnceWithAuditLogAndPreventsDuplicates() throws Exception {
        User admin = userRepository.findByEmailIgnoreCase("bootstrap.admin@shopzy.test").orElseThrow();
        assertThat(admin.getPasswordHash()).startsWith("$2");
        assertThat(admin.getRoles()).extracting("name").containsExactly("ROLE_ADMIN");

        // Second execution does not duplicate
        assertThat(adminBootstrapRunner.provisionIfConfigured()).isFalse();
        assertThat(userRepository.countUsersByRoleName("ROLE_ADMIN")).isEqualTo(1L);

        // Audit log recorded provisioning
        var logs = auditLogRepository.searchLogs("USER", "ADMIN_BOOTSTRAPPED", PageRequest.of(0, 10));
        assertThat(logs.getContent()).isNotEmpty();

        // Bootstrapped admin can log in and access admin overview (via trusted proxy distinct IP)
        MvcResult loginRes = mockMvc.perform(post("/api/v1/auth/login")
                        .header("X-Real-IP", "203.0.113.200")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "bootstrap.admin@shopzy.test",
                                "password", "BootstrapAdmin@2026!"
                        ))))
                .andExpect(status().isOk())
                .andReturn();
        String adminJwt = objectMapper.readTree(loginRes.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();

        mockMvc.perform(get("/api/v1/admin/overview")
                        .header("Authorization", "Bearer " + adminJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.adminEmail").value("bootstrap.admin@shopzy.test"));

        // Normal customer cannot escalate their own role or call admin role endpoints
        MvcResult custReg = mockMvc.perform(post("/api/v1/auth/register")
                        .header("X-Real-IP", "203.0.113.201")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Regular Customer",
                                "email", "regular.cust@shopzy.test",
                                "phone", "9876543210",
                                "password", "CustPass@2026",
                                "confirmPassword", "CustPass@2026"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String custJwt = objectMapper.readTree(custReg.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();
        long custId = objectMapper.readTree(custReg.getResponse().getContentAsString())
                .path("data").path("user").path("id").asLong();

        mockMvc.perform(put("/api/v1/admin/customers/" + custId + "/roles")
                        .header("Authorization", "Bearer " + custJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("roles", java.util.List.of("ROLE_ADMIN")))))
                .andExpect(status().isForbidden());
    }
}
