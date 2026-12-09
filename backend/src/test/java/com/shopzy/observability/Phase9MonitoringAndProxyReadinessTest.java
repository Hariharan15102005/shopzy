package com.shopzy.observability;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopzy.auth.entity.Role;
import com.shopzy.auth.repository.RoleRepository;
import com.shopzy.user.entity.User;
import com.shopzy.user.repository.UserRepository;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.actuate.observability.AutoConfigureObservability;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureObservability
@ActiveProfiles("test")
@ExtendWith(OutputCaptureExtension.class)
class Phase9MonitoringAndProxyReadinessTest {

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

    private String registerCustomerJwt(String email) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Monitor User",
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
            admin.setFullName("Obs Admin");
            admin.setEmail(email);
            admin.setPhone("9899900011");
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
    void healthReadinessAndPrometheusMetricsExposeJvmHttpAndErrorMetrics() throws Exception {
        // Trigger both a successful catalog request behind proxy headers and an application 404 error
        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/products/slug/does-not-exist-phase9"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/actuator/health/readiness"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/actuator/health/liveness"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        MvcResult promRes = mockMvc.perform(get("/actuator/prometheus"))
                .andExpect(status().isOk())
                .andReturn();
        String body = promRes.getResponse().getContentAsString();

        assertThat(body).contains("jvm_memory_used_bytes");
        assertThat(body).contains("http_server_requests_seconds_count");
        assertThat(body).contains("http_server_requests_seconds_bucket");
        assertThat(body).contains("shopzy_application_errors_total");
        assertThat(body).contains("shopzy_http_responses_total");
        assertThat(body).contains("application=\"shopzy-backend\"");
    }

    @Test
    void sensitiveActuatorEndpointsRequireAdminRole() throws Exception {
        String customerJwt = registerCustomerJwt("obs.cust." + UUID.randomUUID() + "@shopzy.test");
        String adminJwt = createAdminJwt("obs.admin." + UUID.randomUUID() + "@shopzy.test");

        mockMvc.perform(get("/actuator/metrics"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/actuator/metrics")
                        .header("Authorization", "Bearer " + customerJwt))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/actuator/metrics")
                        .header("Authorization", "Bearer " + adminJwt))
                .andExpect(status().isOk());

        mockMvc.perform(get("/actuator/health")
                        .header("Authorization", "Bearer " + adminJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components").exists());
    }

    @Test
    void reverseProxyHeadersCorrelationTracingAndPrivacySafeLoggingWork(CapturedOutput output) throws Exception {
        String sentinelSecret = "SuperSecretPasswordDoNotLog!99";

        mockMvc.perform(get("/api/v1/categories")
                        .header("X-Forwarded-Proto", "https")
                        .header("X-Forwarded-Host", "shopzy.local")
                        .header("X-Forwarded-Port", "443")
                        .header("X-Forwarded-For", "203.0.113.50, 127.0.0.1")
                        .header("X-Correlation-ID", "ngx-corr-9001")
                        .header("X-Request-ID", "ngx-req-7001"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Correlation-ID", "ngx-corr-9001"))
                .andExpect(header().string("X-Request-ID", "ngx-req-7001"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .header("X-Correlation-ID", "ngx-corr-auth-fail")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "missing.user@shopzy.test",
                                "password", sentinelSecret
                        ))))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("X-Correlation-ID", "ngx-corr-auth-fail"))
                .andExpect(jsonPath("$.correlationId").value("ngx-corr-auth-fail"));

        String logs = output.getOut() + output.getErr();
        assertThat(logs).contains("event=http_request");
        assertThat(logs).contains("corrId=ngx-corr-9001");
        assertThat(logs).contains("reqId=ngx-req-7001");
        assertThat(logs).contains("clientIp=203.0.113.50");
        assertThat(logs).doesNotContain(sentinelSecret);
    }
}
