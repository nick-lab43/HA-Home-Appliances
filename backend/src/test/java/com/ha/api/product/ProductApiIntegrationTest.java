package com.ha.api.product;

import com.ha.api.HaApiApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        classes = HaApiApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class ProductApiIntegrationTest {

    @Autowired
    private TestRestTemplate http;

    @Test
    void listsSeededProductsFromPostgres() {
        ResponseEntity<List> response = http.getForEntity("/api/products", List.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(8);
        Map firstProduct = (Map) response.getBody().get(0);
        assertThat(firstProduct).containsKeys("id", "sku", "name", "category", "price", "stock", "image");
    }

    @Test
    void filtersProductsByCategory() {
        ResponseEntity<List> response = http.getForEntity(
                "/api/products?category=Refrigerators", List.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        assertThat(((Map) response.getBody().get(0)).get("category")).isEqualTo("Refrigerators");
    }

    @Test
    void returnsAvailableCategories() {
        ResponseEntity<List> response = http.getForEntity("/api/categories", List.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains(
                "Refrigerators", "Washing machines", "Kitchen appliances",
                "Televisions", "Home care");
    }

    @Test
    void returnsNotFoundForUnknownProduct() {
        ResponseEntity<Map> response = http.getForEntity("/api/products/999999", Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).containsEntry("status", 404);
    }
}
