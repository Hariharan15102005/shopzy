package com.shopzy.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopzy.auth.entity.Role;
import com.shopzy.auth.repository.PasswordResetTokenRepository;
import com.shopzy.auth.repository.RefreshTokenRepository;
import com.shopzy.auth.repository.RoleRepository;
import com.shopzy.security.TokenHashUtil;
import com.shopzy.user.entity.User;
import com.shopzy.user.repository.UserRepository;
import jakarta.servlet.http.Cookie;
import java.util.Map;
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
class AuthAndAccountIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MvcResult registerCustomer(String fullName, String email, String phone, String password) throws Exception {
        Map<String, String> body = Map.of(
                "fullName", fullName,
                "email", email,
                "phone", phone,
                "password", password,
                "confirmPassword", password
        );
        return mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andReturn();
    }

    private String extractAccessToken(MvcResult result) throws Exception {
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return root.path("data").path("accessToken").asText();
    }

    private Cookie extractRefreshCookie(MvcResult result) {
        Cookie cookie = result.getResponse().getCookie("shopzy_refresh_token");
        assertThat(cookie).isNotNull();
        assertThat(cookie.getValue()).isNotBlank();
        return cookie;
    }

    @Test
    void registerHashesPasswordWithBcryptSetsHttpOnlyRefreshCookieAndValidatesDuplicates() throws Exception {
        String email = "reg.verify@shopzy.test";
        MvcResult result = registerCustomer("Aarav Mehta", email, "9876543210", "StrongPass@123");
        assertThat(result.getResponse().getStatus()).isEqualTo(201);

        String setCookieHeader = result.getResponse().getHeader("Set-Cookie");
        assertThat(setCookieHeader).contains("shopzy_refresh_token=");
        assertThat(setCookieHeader).contains("HttpOnly");
        assertThat(setCookieHeader).contains("Path=/api/v1/auth");

        Cookie refreshCookie = extractRefreshCookie(result);
        String hashedCookie = TokenHashUtil.sha256(refreshCookie.getValue());
        assertThat(refreshTokenRepository.findByTokenHash(hashedCookie)).isPresent();
        assertThat(refreshTokenRepository.findByTokenHash(refreshCookie.getValue())).isEmpty();

        User saved = userRepository.findByEmailIgnoreCase(email).orElseThrow();
        assertThat(saved.getPasswordHash()).startsWith("$2");
        assertThat(saved.getPasswordHash()).isNotEqualTo("StrongPass@123");
        assertThat(saved.getRoles()).extracting(Role::getName).containsExactly("ROLE_CUSTOMER");

        // Duplicate registration returns 409 Conflict
        MvcResult duplicate = registerCustomer("Aarav Duplicate", email, "9876543210", "StrongPass@123");
        assertThat(duplicate.getResponse().getStatus()).isEqualTo(409);

        // Invalid phone returns 400 Bad Request
        MvcResult invalid = registerCustomer("Bad Phone", "badphone@shopzy.test", "12345", "StrongPass@123");
        assertThat(invalid.getResponse().getStatus()).isEqualTo(400);
    }

    @Test
    void loginJwtValidationAndProtectedProfileEndpoints() throws Exception {
        String email = "profile.verify@shopzy.test";
        registerCustomer("Neha Kapoor", email, "9811122233", "SecretPass@99");

        // Wrong password rejected with 401
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", email,
                                "password", "WrongPassword1"
                        ))))
                .andExpect(status().isUnauthorized());

        // Valid login succeeds
        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", email,
                                "password", "SecretPass@99"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.data.user.email").value(email))
                .andReturn();

        String jwt = extractAccessToken(loginResult);

        // Unauthenticated profile call -> 401
        mockMvc.perform(get("/api/v1/users/me"))
                .andExpect(status().isUnauthorized());

        // Tampered JWT -> 401
        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + jwt + "tampered"))
                .andExpect(status().isUnauthorized());

        // Valid JWT -> 200
        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + jwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fullName").value("Neha Kapoor"))
                .andExpect(jsonPath("$.data.phone").value("9811122233"));

        // Update profile
        mockMvc.perform(put("/api/v1/users/me")
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Neha Sharma",
                                "phone", "9822233344"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fullName").value("Neha Sharma"))
                .andExpect(jsonPath("$.data.phone").value("9822233344"));
    }

    @Test
    void roleBasedAuthorizationPreventsCustomerAccessToAdminEndpoints() throws Exception {
        MvcResult customerReg = registerCustomer("Normal Shopper", "cust.rbac@shopzy.test", "9833344455", "CustomerPass@1");
        String customerJwt = extractAccessToken(customerReg);

        // Unauthenticated -> 401
        mockMvc.perform(get("/api/v1/admin/overview"))
                .andExpect(status().isUnauthorized());

        // Customer role -> 403 Forbidden
        mockMvc.perform(get("/api/v1/admin/overview")
                        .header("Authorization", "Bearer " + customerJwt))
                .andExpect(status().isForbidden());

        // Create an admin user directly via repository for RBAC verification
        Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElseThrow();
        User admin = new User();
        admin.setFullName("Platform Admin");
        admin.setEmail("admin.rbac@shopzy.test");
        admin.setPhone("9899900011");
        admin.setPasswordHash(passwordEncoder.encode("AdminSecret@123"));
        admin.setEnabled(true);
        admin.setEmailVerified(true);
        admin.setAccountLocked(false);
        admin.getRoles().add(adminRole);
        userRepository.save(admin);

        MvcResult adminLogin = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "admin.rbac@shopzy.test",
                                "password", "AdminSecret@123"
                        ))))
                .andExpect(status().isOk())
                .andReturn();

        String adminJwt = extractAccessToken(adminLogin);

        // Admin role -> 200 OK
        mockMvc.perform(get("/api/v1/admin/overview")
                        .header("Authorization", "Bearer " + adminJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.adminEmail").value("admin.rbac@shopzy.test"));
    }

    @Test
    void refreshTokenRotationAndReuseDetectionRevokesEntireSessionChain() throws Exception {
        MvcResult reg = registerCustomer("Rotate User", "rotate@shopzy.test", "9844455566", "RotatePass@12");
        Cookie cookie1 = extractRefreshCookie(reg);

        // First refresh rotates C1 -> C2
        MvcResult refresh1 = mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(cookie1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andReturn();

        Cookie cookie2 = extractRefreshCookie(refresh1);
        assertThat(cookie2.getValue()).isNotEqualTo(cookie1.getValue());

        // Reusing already-rotated C1 fails AND revokes C2 via reuse detection
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(cookie1))
                .andExpect(status().isUnauthorized());

        // Now C2 must also be rejected because the session chain was revoked
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(cookie2))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logoutAndLogoutAllRevokeActiveRefreshSessions() throws Exception {
        String email = "logout.verify@shopzy.test";
        registerCustomer("Logout Tester", email, "9855566677", "LogoutPass@12");

        MvcResult login1 = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", email,
                                "password", "LogoutPass@12"
                        ))))
                .andExpect(status().isOk())
                .andReturn();
        Cookie session1Cookie = extractRefreshCookie(login1);

        // Logout clears cookie and revokes session1
        mockMvc.perform(post("/api/v1/auth/logout")
                        .cookie(session1Cookie))
                .andExpect(status().isOk())
                .andExpect(header().string("Set-Cookie", containsString("Max-Age=0")));

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(session1Cookie))
                .andExpect(status().isUnauthorized());

        // Create two active sessions, then call /logout-all
        MvcResult login2 = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", email,
                                "password", "LogoutPass@12"
                        ))))
                .andReturn();
        MvcResult login3 = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", email,
                                "password", "LogoutPass@12"
                        ))))
                .andReturn();

        String jwt3 = extractAccessToken(login3);
        Cookie cookie2 = extractRefreshCookie(login2);
        Cookie cookie3 = extractRefreshCookie(login3);

        mockMvc.perform(post("/api/v1/auth/logout-all")
                        .header("Authorization", "Bearer " + jwt3))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/auth/refresh").cookie(cookie2))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/v1/auth/refresh").cookie(cookie3))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void changePasswordAndForgotResetPasswordFlow() throws Exception {
        String email = "reset.verify@shopzy.test";
        MvcResult reg = registerCustomer("Reset Tester", email, "9866677788", "InitialPass@1");
        String jwt = extractAccessToken(reg);
        Cookie initialCookie = extractRefreshCookie(reg);

        // Change password revokes active refresh tokens
        mockMvc.perform(put("/api/v1/users/me/password")
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "currentPassword", "InitialPass@1",
                                "newPassword", "ChangedPass@2",
                                "confirmPassword", "ChangedPass@2"
                        ))))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/auth/refresh").cookie(initialCookie))
                .andExpect(status().isUnauthorized());

        // Request forgot password code (returned in test profile)
        MvcResult forgotRes = mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", email))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.devResetCode").isNotEmpty())
                .andReturn();

        String devCode = objectMapper.readTree(forgotRes.getResponse().getContentAsString())
                .path("data").path("devResetCode").asText();

        // Wrong code rejected
        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", email,
                                "resetCode", "000000",
                                "newPassword", "FinalPass@3",
                                "confirmPassword", "FinalPass@3"
                        ))))
                .andExpect(status().isUnauthorized());

        // Valid code resets password
        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", email,
                                "resetCode", devCode,
                                "newPassword", "FinalPass@3",
                                "confirmPassword", "FinalPass@3"
                        ))))
                .andExpect(status().isOk());

        // Can sign in with FinalPass@3
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", email,
                                "password", "FinalPass@3"
                        ))))
                .andExpect(status().isOk());
    }

    @Test
    void addressManagementCrudAndStrictCustomerOwnershipIsolation() throws Exception {
        MvcResult ownerReg = registerCustomer("Owner A", "owner.a@shopzy.test", "9877788899", "OwnerPass@123");
        String ownerJwt = extractAccessToken(ownerReg);

        MvcResult otherReg = registerCustomer("Other B", "other.b@shopzy.test", "9800011122", "OtherPass@123");
        String otherJwt = extractAccessToken(otherReg);

        // First address becomes default automatically
        MvcResult addr1Res = mockMvc.perform(post("/api/v1/addresses")
                        .header("Authorization", "Bearer " + ownerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Owner A",
                                "phone", "9877788899",
                                "addressLine1", "10 MG Road, Indiranagar",
                                "city", "Bengaluru",
                                "state", "Karnataka",
                                "postalCode", "560038",
                                "addressType", "HOME",
                                "isDefault", false
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.isDefault").value(true))
                .andReturn();

        long addr1Id = objectMapper.readTree(addr1Res.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // Second address marked default flips previous default
        MvcResult addr2Res = mockMvc.perform(post("/api/v1/addresses")
                        .header("Authorization", "Bearer " + ownerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Owner Office",
                                "phone", "9877788899",
                                "addressLine1", "42 Cyber Park, Whitefield",
                                "city", "Bengaluru",
                                "state", "Karnataka",
                                "postalCode", "560066",
                                "addressType", "WORK",
                                "isDefault", true
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.isDefault").value(true))
                .andReturn();

        long addr2Id = objectMapper.readTree(addr2Res.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // Another customer cannot access, update, default, or delete Owner A's address
        mockMvc.perform(put("/api/v1/addresses/" + addr1Id)
                        .header("Authorization", "Bearer " + otherJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Hacker",
                                "phone", "9800011122",
                                "addressLine1", "Hijack Street 1",
                                "city", "Mumbai",
                                "state", "Maharashtra",
                                "postalCode", "400001",
                                "addressType", "HOME"
                        ))))
                .andExpect(status().isNotFound());

        mockMvc.perform(patch("/api/v1/addresses/" + addr1Id + "/default")
                        .header("Authorization", "Bearer " + otherJwt))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/v1/addresses/" + addr1Id)
                        .header("Authorization", "Bearer " + otherJwt))
                .andExpect(status().isNotFound());

        // Owner A deletes default addr2 -> addr1 is promoted to default
        mockMvc.perform(delete("/api/v1/addresses/" + addr2Id)
                        .header("Authorization", "Bearer " + ownerJwt))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/addresses")
                        .header("Authorization", "Bearer " + ownerJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].id").value(addr1Id))
                .andExpect(jsonPath("$.data[0].isDefault").value(true));
    }
}
