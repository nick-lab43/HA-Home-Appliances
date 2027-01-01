package com.ha.api.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record OrderRequest(
        @NotBlank @Size(max = 160) String customerName,
        @NotBlank @Email @Size(max = 254) String customerEmail,
        @NotBlank @Size(max = 40) String customerPhone,
        @NotBlank @Size(max = 2000) String deliveryAddress,
        @NotBlank @Size(max = 80) String paymentMethod,
        @NotEmpty @Size(max = 50) List<@Valid OrderItemRequest> items
) {
    public record OrderItemRequest(
            @NotNull @Positive Long productId,
            @NotNull @Positive @Max(100) Integer quantity
    ) {}
}