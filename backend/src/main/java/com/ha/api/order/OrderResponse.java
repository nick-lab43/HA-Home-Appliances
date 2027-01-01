package com.ha.api.order;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record OrderResponse(
        String orderReference,
        String status,
        BigDecimal total,
        OffsetDateTime createdAt,
        List<Item> items
) {
    public record Item(Long productId, String sku, String productName,
                       BigDecimal unitPrice, Integer quantity, BigDecimal lineTotal) {}
}