package com.example.store;

import com.example.store.model.Product;
import com.example.store.repo.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class StoreApplicationTests {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;

    @Autowired UserRepository userRepo;
    @Autowired SessionRepository sessionRepo;
    @Autowired ProductRepository productRepo;
    @Autowired CartItemRepository cartRepo;
    @Autowired OrderRepository orderRepo;

    @BeforeEach
    void cleanAndSeed() {
        cartRepo.deleteAll();
        orderRepo.deleteAll();
        sessionRepo.deleteAll();
        userRepo.deleteAll();
        productRepo.deleteAll();

        productRepo.save(new Product("2411", "Nail gun", 8, new BigDecimal("23.95")));
        productRepo.save(new Product("363", "Hammer", 25, new BigDecimal("10.00")));
        productRepo.save(new Product("777", "Screwdriver set", 12, new BigDecimal("15.50")));
    }

    private String json(Object o) throws Exception {
        return om.writeValueAsString(o);
    }

    private String registerAndLogin(String email, String password) throws Exception {
        mvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", email, "password", password))))
                .andExpect(status().isOk());

        var res = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", email, "password", password))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn();

        JsonNode node = om.readTree(res.getResponse().getContentAsString());
        String sessionId = node.get("sessionId").asText();
        assertThat(sessionId).isNotBlank();
        return sessionId;
    }

    @Test
    void register_ok_and_conflict() throws Exception {
        mvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", "a@a.com", "password", "123"))))
                .andExpect(status().isOk());

        mvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", "a@a.com", "password", "123"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void login_returns_sessionId_and_bad_credentials_401() throws Exception {
        mvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", "u@x.com", "password", "pass"))))
                .andExpect(status().isOk());

        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", "u@x.com", "password", "pass"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionId").isNotEmpty())
                .andExpect(jsonPath("$.expiresAt").isNotEmpty());

        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", "u@x.com", "password", "wrong"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void get_products_returns_seeded_list() throws Exception {
        mvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[?(@.id=='363')].title").exists());
    }

    @Test
    void cart_requires_session_header() throws Exception {
        mvc.perform(get("/api/cart"))
                .andExpect(status().isUnauthorized());

        mvc.perform(post("/api/cart/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("id", "363", "quantity", 1))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void cart_add_view_update_remove_flow() throws Exception {
        String sessionId = registerAndLogin("cart@test.com", "123");

        mvc.perform(post("/api/cart/items")
                        .header("X-Session-Id", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("id", "363", "quantity", 2))))
                .andExpect(status().isOk());

        mvc.perform(get("/api/cart")
                        .header("X-Session-Id", sessionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].ordinal").value(1))
                .andExpect(jsonPath("$.items[0].productId").value("363"))
                .andExpect(jsonPath("$.items[0].quantity").value(2))
                .andExpect(jsonPath("$.subtotal").value("20.00"));

        mvc.perform(patch("/api/cart/items/1")
                        .header("X-Session-Id", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("quantity", 3))))
                .andExpect(status().isOk());

        mvc.perform(get("/api/cart")
                        .header("X-Session-Id", sessionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].quantity").value(3))
                .andExpect(jsonPath("$.subtotal").value("30.00"));

        mvc.perform(delete("/api/cart/items/1")
                        .header("X-Session-Id", sessionId))
                .andExpect(status().isOk());

        mvc.perform(get("/api/cart")
                        .header("X-Session-Id", sessionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(0))
                .andExpect(jsonPath("$.subtotal").value("0"));
    }

    @Test
    void cart_add_insufficient_stock_returns_409() throws Exception {
        String sessionId = registerAndLogin("stock@test.com", "123");

        mvc.perform(post("/api/cart/items")
                        .header("X-Session-Id", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("id", "2411", "quantity", 999))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void checkout_creates_order_decreases_stock_and_clears_cart() throws Exception {
        String sessionId = registerAndLogin("checkout@test.com", "123");

        mvc.perform(post("/api/cart/items")
                        .header("X-Session-Id", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("id", "363", "quantity", 2))))
                .andExpect(status().isOk());

        var checkoutRes = mvc.perform(post("/api/checkout")
                        .header("X-Session-Id", sessionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").isNotEmpty())
                .andExpect(jsonPath("$.total").value("20.00"))
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andReturn();

        JsonNode node = om.readTree(checkoutRes.getResponse().getContentAsString());
        String orderId = node.get("orderId").asText();
        assertThat(orderRepo.findById(orderId)).isPresent();

        mvc.perform(get("/api/cart")
                        .header("X-Session-Id", sessionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(0))
                .andExpect(jsonPath("$.subtotal").value("0"));

        Product hammer = productRepo.findById("363").orElseThrow();
        assertThat(hammer.getAvailable()).isEqualTo(23);
    }

    @Test
    void orders_list_returns_user_orders() throws Exception {
        String sessionId = registerAndLogin("orders@test.com", "123");

        mvc.perform(post("/api/cart/items")
                        .header("X-Session-Id", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("id", "777", "quantity", 1))))
                .andExpect(status().isOk());

        mvc.perform(post("/api/checkout")
                        .header("X-Session-Id", sessionId))
                .andExpect(status().isOk());

        mvc.perform(get("/api/orders")
                        .header("X-Session-Id", sessionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].orderId").isNotEmpty())
                .andExpect(jsonPath("$[0].total").value("15.50"))
                .andExpect(jsonPath("$[0].status").value("CONFIRMED"));
    }
}
