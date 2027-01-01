package com.ha.api.admin;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record AdminOrderResponse(
        String orderReference,
        String status,
        String customerName,
        String customerEmail,
        String customerPhone,
        String deliveryAddress,
        String paymentMethod,
        BigDecimal total,
        OffsetDateTime createdAt,
        List<Item> items
) {
    public record Item(Long productId, String sku, String productName,
                       BigDecimal unitPrice, Integer quantity, BigDecimal lineTotal) {}
}
