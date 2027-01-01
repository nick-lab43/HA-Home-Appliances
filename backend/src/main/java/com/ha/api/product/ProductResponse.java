package com.ha.api.product;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String sku,
        String name,
        String brand,
        String category,
        String description,
        BigDecimal price,
        Integer stock,
        String image,
        boolean active
) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(), product.getSku(), product.getName(), product.getBrand(),
                product.getCategory(), product.getDescription(), product.getPrice(),
                product.getStock(), product.getImageUrl(), product.getActive()
        );
    }
}