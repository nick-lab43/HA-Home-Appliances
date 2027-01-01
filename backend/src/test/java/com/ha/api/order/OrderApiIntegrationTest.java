package com.ha.api.order;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "app.admin.username=ha-admin",
                "app.admin.password=test-admin-password"
        }
)
class OrderApiIntegrationTest {
    @Autowired TestRestTemplate http;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void resetDatabase() {
        jdbc.update("DELETE FROM customer_orders");
        jdbc.update("UPDATE products SET stock = 8 WHERE id = 1");
    }

    private TestRestTemplate admin() {
        return http.withBasicAuth("ha-admin", "test-admin-password");
    }

    private Map<String, Object> request(int quantity) {
        return Map.of(
                "customerName", "Test Customer",
                "customerEmail", "test@example.com",
                "customerPhone", "+27123456789",
                "deliveryAddress", "1 Test Street, Durban",
                "paymentMethod", "Cash on delivery (simulation)",
                "items", List.of(Map.of("productId", 1, "quantity", quantity))
        );
    }

    private String placeOrder(int quantity) {
        ResponseEntity<Map> response = http.postForEntity("/api/orders", request(quantity), Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        return response.getBody().get("orderReference").toString();
    }

    @Test
    void placesOrderAndDeductsStockInDatabase() {
        ResponseEntity<Map> response = http.postForEntity("/api/orders", request(2), Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody().get("orderReference").toString()).startsWith("HA-");
        assertThat(((Number) response.getBody().get("total")).doubleValue()).isEqualTo(15998.00);
        assertThat(jdbc.queryForObject("SELECT stock FROM products WHERE id = 1", Integer.class)).isEqualTo(6);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM customer_orders", Integer.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM order_items", Integer.class)).isEqualTo(1);
    }

    @Test
    void rejectsOrderWhenStockIsInsufficientWithoutChangingStock() {
        ResponseEntity<Map> response = http.postForEntity("/api/orders", request(9), Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody().get("status")).isEqualTo(409);
        assertThat(jdbc.queryForObject("SELECT stock FROM products WHERE id = 1", Integer.class)).isEqualTo(8);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM customer_orders", Integer.class)).isZero();
    }

    @Test
    void rejectsDuplicateProductLines() {
        Map<String, Object> body = Map.of(
                "customerName", "Test Customer",
                "customerEmail", "test@example.com",
                "customerPhone", "+27123456789",
                "deliveryAddress", "1 Test Street, Durban",
                "paymentMethod", "Cash on delivery (simulation)",
                "items", List.of(Map.of("productId", 1, "quantity", 1),
                        Map.of("productId", 1, "quantity", 1))
        );
        ResponseEntity<Map> response = http.postForEntity("/api/orders", body, Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(jdbc.queryForObject("SELECT stock FROM products WHERE id = 1", Integer.class)).isEqualTo(8);
    }

    @Test
    void cancellationRestoresStockAndChangesOrderStatus() {
        String reference = placeOrder(3);
        assertThat(jdbc.queryForObject("SELECT stock FROM products WHERE id = 1", Integer.class)).isEqualTo(5);
        ResponseEntity<Map> response = admin().postForEntity(
                "/api/orders/" + reference + "/cancel", null, Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().get("status")).isEqualTo("CANCELLED");
        assertThat(jdbc.queryForObject("SELECT stock FROM products WHERE id = 1", Integer.class)).isEqualTo(8);
        assertThat(jdbc.queryForObject("SELECT status FROM customer_orders WHERE order_reference = ?",
                String.class, reference)).isEqualTo("CANCELLED");
    }

    @Test
    void repeatedCancellationDoesNotRestoreStockTwice() {
        String reference = placeOrder(3);
        ResponseEntity<Map> first = admin().postForEntity(
                "/api/orders/" + reference + "/cancel", null, Map.class);
        ResponseEntity<Map> second = admin().postForEntity(
                "/api/orders/" + reference + "/cancel", null, Map.class);
        assertThat(first.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(second.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(jdbc.queryForObject("SELECT stock FROM products WHERE id = 1", Integer.class)).isEqualTo(8);
    }

    @Test
    void cancellationReturnsNotFoundForUnknownOrder() {
        ResponseEntity<Map> response = admin().postForEntity(
                "/api/orders/HA-DOESNOTEXIST/cancel", null, Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void cancellationRequiresAdministratorAuthentication() {
        String reference = placeOrder(1);
        ResponseEntity<Map> response = http.postForEntity(
                "/api/orders/" + reference + "/cancel", null, Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(jdbc.queryForObject("SELECT stock FROM products WHERE id = 1", Integer.class)).isEqualTo(7);
    }

    @Test
    void administratorCanAccessDashboardAndOrders() {
        ResponseEntity<Map> identity = admin().getForEntity("/api/admin/me", Map.class);
        ResponseEntity<Map> dashboard = admin().getForEntity("/api/admin/dashboard", Map.class);
        ResponseEntity<List> orders = admin().getForEntity("/api/admin/orders", List.class);
        assertThat(identity.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(identity.getBody().get("role")).isEqualTo("ADMIN");
        assertThat(dashboard.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(dashboard.getBody()).containsKeys("totalOrders", "placedOrders",
                "cancelledOrders", "placedRevenue", "totalProducts", "lowStockProducts");
        assertThat(orders.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void administratorEndpointsRejectUnauthenticatedRequests() {
        assertThat(http.getForEntity("/api/admin/dashboard", Map.class).getStatusCode())
                .isEqualTo(HttpStatus.UNAUTHORIZED);
    }
}
