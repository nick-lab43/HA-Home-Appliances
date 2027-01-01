package com.ha.api.product;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    @Mock
    private Product product;

    private ProductService service;

    @BeforeEach
    void setUp() {
        service = new ProductService(repository);
    }

    @Test
    void returnsAllActiveProductsWhenCategoryIsMissing() {
        when(repository.findAllByActiveTrueOrderByIdAsc()).thenReturn(List.of(product));
        stubProduct(product, 1L, "HA-FRIDGE-001", "Double-door refrigerator", "Refrigerators");

        List<ProductResponse> result = service.findProducts(null);

        assertEquals(1, result.size());
        assertEquals("Double-door refrigerator", result.get(0).name());
        assertEquals("Refrigerators", result.get(0).category());
        verify(repository).findAllByActiveTrueOrderByIdAsc();
    }

    @Test
    void trimsCategoryBeforeSearching() {
        when(repository.findAllByActiveTrueAndCategoryIgnoreCaseOrderByIdAsc("Refrigerators"))
                .thenReturn(List.of(product));
        stubProduct(product, 1L, "HA-FRIDGE-001", "Double-door refrigerator", "Refrigerators");

        List<ProductResponse> result = service.findProducts("  Refrigerators  ");

        assertEquals(1, result.size());
        verify(repository).findAllByActiveTrueAndCategoryIgnoreCaseOrderByIdAsc("Refrigerators");
    }

    @Test
    void throwsWhenProductDoesNotExistOrIsInactive() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> service.findProduct(99L));
    }

    @Test
    void returnsDistinctCategoriesInCatalogueOrder() {
        Product second = mock(Product.class);
        when(repository.findAllByActiveTrueOrderByIdAsc()).thenReturn(List.of(product, second));
        when(product.getCategory()).thenReturn("Refrigerators");
        when(second.getCategory()).thenReturn("Televisions");

        assertEquals(List.of("Refrigerators", "Televisions"), service.findCategories());
    }

    private void stubProduct(Product target, Long id, String sku, String name, String category) {
        when(target.getId()).thenReturn(id);
        when(target.getSku()).thenReturn(sku);
        when(target.getName()).thenReturn(name);
        when(target.getBrand()).thenReturn("HA Demo");
        when(target.getCategory()).thenReturn(category);
        when(target.getDescription()).thenReturn("Demo product description");
        when(target.getPrice()).thenReturn(new BigDecimal("7999.00"));
        when(target.getStock()).thenReturn(8);
        when(target.getImageUrl()).thenReturn("https://example.com/product.jpg");
        when(target.getActive()).thenReturn(true);
    }
}
