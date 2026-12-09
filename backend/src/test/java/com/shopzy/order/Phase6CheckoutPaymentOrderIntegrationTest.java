package com.shopzy.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopzy.auth.entity.Role;
import com.shopzy.auth.repository.RoleRepository;
import com.shopzy.catalog.entity.Product;
import com.shopzy.catalog.repository.ProductRepository;
import com.shopzy.inventory.dto.InventoryDto;
import com.shopzy.inventory.service.InventoryService;
import com.shopzy.user.entity.User;
import com.shopzy.user.repository.UserRepository;
import java.math.BigDecimal;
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
class Phase6CheckoutPaymentOrderIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String registerAndGetJwt(String email) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Buyer " + email,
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
            admin.setFullName("Order Admin");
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

    private long createAddress(String jwt) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/addresses")
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Aarav Mehta",
                                "phone", "9876543210",
                                "addressLine1", "Flat 402, Lotus Residency",
                                "city", "Bengaluru",
                                "state", "Karnataka",
                                "postalCode", "560038",
                                "addressType", "HOME",
                                "isDefault", true
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString())
                .path("data").path("id").asLong();
    }

    @Test
    void fullPurchaseJourneyWithCodIdempotencyInventoryReservationAndInvoice() throws Exception {
        String buyerJwt = registerAndGetJwt("buyer.cod@shopzy.test");
        String otherJwt = registerAndGetJwt("other.buyer@shopzy.test");
        long addressId = createAddress(buyerJwt);

        Product product = productRepository.findBySlugAndActiveTrue("apple-iphone-15-128gb-black")
                .orElseThrow();
        InventoryDto beforeInv = inventoryService.getInventoryByProductId(product.getId());

        // Add 2 units to cart & apply WELCOME10
        mockMvc.perform(post("/api/v1/cart/items")
                        .header("Authorization", "Bearer " + buyerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "productId", product.getId(),
                                "quantity", 2
                        ))))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/cart/coupon")
                        .header("Authorization", "Bearer " + buyerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("code", "WELCOME10"))))
                .andExpect(status().isOk());

        // Checkout summary calculates tax + express shipping
        MvcResult summaryRes = mockMvc.perform(post("/api/v1/checkout/summary")
                        .header("Authorization", "Bearer " + buyerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "addressId", addressId,
                                "deliveryOption", "EXPRESS"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.readyForCheckout").value(true))
                .andExpect(jsonPath("$.data.shippingFee").value(99.00))
                .andExpect(jsonPath("$.data.couponDiscount").value(1500.00))
                .andReturn();
        BigDecimal expectedGrandTotal = objectMapper.readTree(summaryRes.getResponse().getContentAsString())
                .path("data").path("grandTotal").decimalValue();

        String idemKey = "idem-" + UUID.randomUUID();

        // Place COD order
        MvcResult orderRes = mockMvc.perform(post("/api/v1/checkout/orders")
                        .header("Authorization", "Bearer " + buyerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "addressId", addressId,
                                "deliveryOption", "EXPRESS",
                                "paymentMethod", "COD",
                                "idempotencyKey", idemKey
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.data.payment.status").value("PENDING"))
                .andExpect(jsonPath("$.data.payment.gatewayConfigured").value(false))
                .andExpect(jsonPath("$.data.shipment.trackingNumber").isNotEmpty())
                .andReturn();

        JsonNode orderNode = objectMapper.readTree(orderRes.getResponse().getContentAsString()).path("data");
        String orderRef = orderNode.path("orderReference").asText();
        assertThat(orderNode.path("grandTotal").decimalValue()).isEqualByComparingTo(expectedGrandTotal);

        // Verify inventory reserved & cart cleared
        InventoryDto afterOrderInv = inventoryService.getInventoryByProductId(product.getId());
        assertThat(afterOrderInv.availableStock()).isEqualTo(beforeInv.availableStock() - 2);
        assertThat(afterOrderInv.reservedStock()).isEqualTo(beforeInv.reservedStock() + 2);

        mockMvc.perform(get("/api/v1/cart").header("Authorization", "Bearer " + buyerJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalItemsCount").value(0));

        // Duplicate order prevention with same idempotencyKey
        mockMvc.perform(post("/api/v1/checkout/orders")
                        .header("Authorization", "Bearer " + buyerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "addressId", addressId,
                                "deliveryOption", "EXPRESS",
                                "paymentMethod", "COD",
                                "idempotencyKey", idemKey
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.orderReference").value(orderRef));

        // Inventory must not be double-reserved
        InventoryDto afterReplayInv = inventoryService.getInventoryByProductId(product.getId());
        assertThat(afterReplayInv.availableStock()).isEqualTo(afterOrderInv.availableStock());

        // Order history & customer isolation
        mockMvc.perform(get("/api/v1/orders").header("Authorization", "Bearer " + buyerJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1));

        mockMvc.perform(get("/api/v1/orders/" + orderRef).header("Authorization", "Bearer " + otherJwt))
                .andExpect(status().isNotFound());

        // Invoice JSON & printable text download
        mockMvc.perform(get("/api/v1/orders/" + orderRef + "/invoice").header("Authorization", "Bearer " + buyerJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.invoiceNumber").value("INV-" + orderRef));

        mockMvc.perform(get("/api/v1/orders/" + orderRef + "/invoice/download").header("Authorization", "Bearer " + buyerJwt))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString(orderRef)));
    }

    @Test
    void paymentSimulationFailureRollbackPendingCompletionAndCardLast4Validation() throws Exception {
        String jwt = registerAndGetJwt("buyer.pay@shopzy.test");
        long addressId = createAddress(jwt);
        Product product = productRepository.findBySlugAndActiveTrue("samsung-galaxy-s24-5g-256gb")
                .orElseThrow();
        InventoryDto initialInv = inventoryService.getInventoryByProductId(product.getId());

        mockMvc.perform(post("/api/v1/cart/items")
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "productId", product.getId(),
                                "quantity", 1
                        ))))
                .andExpect(status().isOk());

        // Simulated UPI failure -> 402 Payment Required, inventory rolled back, cart intact
        mockMvc.perform(post("/api/v1/checkout/orders")
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "addressId", addressId,
                                "deliveryOption", "STANDARD",
                                "paymentMethod", "UPI_SIMULATED",
                                "idempotencyKey", "pay-fail-" + UUID.randomUUID(),
                                "simulateOutcome", "FAILURE",
                                "sandboxVpa", "buyer@okaxis"
                        ))))
                .andExpect(status().isPaymentRequired());

        assertThat(inventoryService.getInventoryByProductId(product.getId()).availableStock())
                .isEqualTo(initialInv.availableStock());

        mockMvc.perform(get("/api/v1/cart").header("Authorization", "Bearer " + jwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalItemsCount").value(1));

        // Passing full card number instead of 4-digit label is rejected at validation layer
        mockMvc.perform(post("/api/v1/checkout/orders")
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "addressId", addressId,
                                "deliveryOption", "STANDARD",
                                "paymentMethod", "CARD_SIMULATED",
                                "idempotencyKey", "pay-bad-" + UUID.randomUUID(),
                                "cardLast4Label", "4111111111114242"
                        ))))
                .andExpect(status().isBadRequest());

        // Simulated Card PENDING -> complete-payment -> CONFIRMED + PAID
        MvcResult pendingRes = mockMvc.perform(post("/api/v1/checkout/orders")
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "addressId", addressId,
                                "deliveryOption", "STANDARD",
                                "paymentMethod", "CARD_SIMULATED",
                                "idempotencyKey", "pay-pend-" + UUID.randomUUID(),
                                "simulateOutcome", "PENDING",
                                "cardLast4Label", "4242"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andExpect(jsonPath("$.data.payable").value(true))
                .andExpect(jsonPath("$.data.payment.maskedInstrument").value("Sandbox Card •••• 4242"))
                .andReturn();

        String orderRef = objectMapper.readTree(pendingRes.getResponse().getContentAsString())
                .path("data").path("orderReference").asText();

        mockMvc.perform(post("/api/v1/orders/" + orderRef + "/complete-payment")
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("simulateOutcome", "SUCCESS"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.data.payment.status").value("PAID"))
                .andExpect(jsonPath("$.data.payable").value(false));

        // Cancel paid order -> releases inventory & issues processed refund
        mockMvc.perform(post("/api/v1/orders/" + orderRef + "/cancel")
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("reason", "Changed mind"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("REFUNDED"))
                .andExpect(jsonPath("$.data.refunds[0].status").value("PROCESSED"));

        assertThat(inventoryService.getInventoryByProductId(product.getId()).availableStock())
                .isEqualTo(initialInv.availableStock());
    }

    @Test
    void orderStatusTransitionsReturnAndRefundWorkflowEnforcesStateMachine() throws Exception {
        String buyerJwt = registerAndGetJwt("buyer.lifecycle@shopzy.test");
        String adminJwt = createAdminJwt("admin.lifecycle@shopzy.test");
        long addressId = createAddress(buyerJwt);

        Product product = productRepository.findBySlugAndActiveTrue("oneplus-12r-5g-256gb")
                .orElseThrow();
        InventoryDto startInv = inventoryService.getInventoryByProductId(product.getId());

        mockMvc.perform(post("/api/v1/cart/items")
                        .header("Authorization", "Bearer " + buyerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "productId", product.getId(),
                                "quantity", 1
                        ))))
                .andExpect(status().isOk());

        MvcResult orderRes = mockMvc.perform(post("/api/v1/checkout/orders")
                        .header("Authorization", "Bearer " + buyerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "addressId", addressId,
                                "deliveryOption", "SAME_DAY",
                                "paymentMethod", "COD",
                                "idempotencyKey", "life-" + UUID.randomUUID()
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String orderRef = objectMapper.readTree(orderRes.getResponse().getContentAsString())
                .path("data").path("orderReference").asText();

        // Invalid transition CONFIRMED -> DELIVERED rejected (409)
        mockMvc.perform(patch("/api/v1/admin/orders/" + orderRef + "/status")
                        .header("Authorization", "Bearer " + adminJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("nextStatus", "DELIVERED"))))
                .andExpect(status().isConflict());

        // Valid chain: CONFIRMED -> PROCESSING -> SHIPPED
        mockMvc.perform(patch("/api/v1/admin/orders/" + orderRef + "/status")
                        .header("Authorization", "Bearer " + adminJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("nextStatus", "PROCESSING"))))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/v1/admin/orders/" + orderRef + "/status")
                        .header("Authorization", "Bearer " + adminJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("nextStatus", "SHIPPED"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.cancellable").value(false));

        // Customer cannot cancel once SHIPPED
        mockMvc.perform(post("/api/v1/orders/" + orderRef + "/cancel")
                        .header("Authorization", "Bearer " + buyerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("reason", "Too late"))))
                .andExpect(status().isConflict());

        // OUT_FOR_DELIVERY -> DELIVERED (commits reserved stock & marks COD paid)
        mockMvc.perform(patch("/api/v1/admin/orders/" + orderRef + "/status")
                        .header("Authorization", "Bearer " + adminJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("nextStatus", "OUT_FOR_DELIVERY"))))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/v1/admin/orders/" + orderRef + "/status")
                        .header("Authorization", "Bearer " + adminJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("nextStatus", "DELIVERED"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.returnable").value(true))
                .andExpect(jsonPath("$.data.payment.status").value("PAID"));

        assertThat(inventoryService.getInventoryByProductId(product.getId()).reservedStock())
                .isEqualTo(startInv.reservedStock());

        // Return -> RETURNED (restocks!) -> REFUNDED
        mockMvc.perform(post("/api/v1/orders/" + orderRef + "/return")
                        .header("Authorization", "Bearer " + buyerJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "reason", "Screen defect",
                                "comments", "Dead pixel"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("RETURN_REQUESTED"));

        mockMvc.perform(patch("/api/v1/admin/orders/" + orderRef + "/status")
                        .header("Authorization", "Bearer " + adminJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("nextStatus", "RETURNED"))))
                .andExpect(status().isOk());

        assertThat(inventoryService.getInventoryByProductId(product.getId()).availableStock())
                .isEqualTo(startInv.availableStock());

        mockMvc.perform(patch("/api/v1/admin/orders/" + orderRef + "/status")
                        .header("Authorization", "Bearer " + adminJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("nextStatus", "REFUNDED"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("REFUNDED"))
                .andExpect(jsonPath("$.data.refunds[0].status").value("PROCESSED"));
    }
}
