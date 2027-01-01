package com.ha.api.product;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ProductService {
    private final ProductRepository products;

    public ProductService(ProductRepository products) {
        this.products = products;
    }

    public List<ProductResponse> findProducts(String category) {
        List<Product> result = category == null || category.isBlank()
                ? products.findAllByActiveTrueOrderByIdAsc()
                : products.findAllByActiveTrueAndCategoryIgnoreCaseOrderByIdAsc(category.trim());
        return result.stream().map(ProductResponse::from).toList();
    }

    public ProductResponse findProduct(Long id) {
        Product product = products.findById(id)
                .filter(Product::getActive)
                .orElseThrow(() -> new ProductNotFoundException(id));
        return ProductResponse.from(product);
    }

    public List<String> findCategories() {
        return products.findAllByActiveTrueOrderByIdAsc().stream()
                .map(Product::getCategory).distinct().toList();
    }
}