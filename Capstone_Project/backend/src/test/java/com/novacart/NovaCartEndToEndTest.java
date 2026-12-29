package com.novacart;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class NovaCartEndToEndTest {

    @Autowired private MockMvc mockMvc;
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void fullCustomerAndAdminFlowWorks() throws Exception {
        // 1. Public product listing & search
        mockMvc.perform(get("/api/products?q=ceramic"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))));

        // 2. Register a new customer
        String regResp = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Test Shopper\",\"email\":\"shopper@test.local\",\"password\":\"Test@1234\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token", not(emptyString())))
                .andReturn().getResponse().getContentAsString();
        JsonNode regJson = mapper.readTree(regResp);
        String custToken = regJson.get("token").asText();
        long custId = regJson.get("user").get("id").asLong();

        // 3. Add product to cart
        mockMvc.perform(post("/api/cart/" + custId + "/items")
                        .header("Authorization", "Bearer " + custToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":1,\"productName\":\"Artisan Ceramic Pour-Over Set\",\"productSku\":\"NC-HL-001\",\"imageUrl\":\"/images/ceramic-pour-over.jpg\",\"unitPrice\":5499,\"quantity\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(1)));

        // 4. Customer cannot access admin summary (403)
        mockMvc.perform(get("/api/orders/summary/admin")
                        .header("Authorization", "Bearer " + custToken))
                .andExpect(status().isForbidden());

        // 5. Place order with simulated card
        String orderResp = mockMvc.perform(post("/api/orders")
                        .header("Authorization", "Bearer " + custToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "authUserId": %d,
                                  "customerName": "Test Shopper",
                                  "customerEmail": "shopper@test.local",
                                  "paymentMethod": "SIMULATED_CARD",
                                  "paymentDetails": "VISA **** 4242",
                                  "shippingRecipient": "Test Shopper",
                                  "shippingPhone": "+91 99999 00000",
                                  "shippingLine1": "10 MG Road",
                                  "shippingCity": "Hyderabad",
                                  "shippingState": "Telangana",
                                  "shippingPostalCode": "500001",
                                  "items": [{"productId":1,"productName":"Artisan Ceramic Pour-Over Set","productSku":"NC-HL-001","imageUrl":"/images/ceramic-pour-over.jpg","unitPrice":5499,"quantity":2}]
                                }
                                """.formatted(custId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.paymentStatus").value("COMPLETED"))
                .andExpect(jsonPath("$.status").value("PLACED"))
                .andReturn().getResponse().getContentAsString();
        long orderId = mapper.readTree(orderResp).get("id").asLong();

        // 6. Cart automatically cleared
        mockMvc.perform(get("/api/cart/" + custId)
                        .header("Authorization", "Bearer " + custToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(0)));

        // 7. Admin login & status update
        String adminResp = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@novacart.local\",\"password\":\"Admin@123\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String adminToken = mapper.readTree(adminResp).get("token").asText();

        mockMvc.perform(patch("/api/orders/" + orderId + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"SHIPPED\",\"location\":\"Hyderabad Hub\",\"description\":\"Left warehouse\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SHIPPED"));

        // 8. Admin summary works
        mockMvc.perform(get("/api/orders/summary/admin")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalOrders", greaterThanOrEqualTo(2)));

        // 9. Delivery timeline recorded both PLACED and SHIPPED
        mockMvc.perform(get("/api/deliveries/order/" + orderId)
                        .header("Authorization", "Bearer " + custToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.events", hasSize(2)));

        // 10. Simulated decline with card ending in 0000
        mockMvc.perform(post("/api/orders")
                        .header("Authorization", "Bearer " + custToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "authUserId": %d,
                                  "customerName": "Test Shopper",
                                  "customerEmail": "shopper@test.local",
                                  "paymentMethod": "SIMULATED_CARD",
                                  "paymentDetails": "VISA **** 0000",
                                  "shippingRecipient": "Test Shopper",
                                  "shippingPhone": "+91 99999 00000",
                                  "shippingLine1": "10 MG Road",
                                  "shippingCity": "Hyderabad",
                                  "shippingState": "Telangana",
                                  "shippingPostalCode": "500001",
                                  "items": [{"productId":1,"productName":"Artisan Ceramic Pour-Over Set","productSku":"NC-HL-001","imageUrl":"/images/ceramic-pour-over.jpg","unitPrice":5499,"quantity":1}]
                                }
                                """.formatted(custId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.paymentStatus").value("FAILED"))
                .andExpect(jsonPath("$.status").value("PAYMENT_FAILED"));
    }
}
