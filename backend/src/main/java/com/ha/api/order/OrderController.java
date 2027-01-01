package com.ha.api.order;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orders;

    public OrderController(OrderService orders) { this.orders = orders; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse placeOrder(@Valid @RequestBody OrderRequest request) {
        return orders.placeOrder(request);
    }

    @PostMapping("/{reference}/cancel")
    public OrderResponse cancelOrder(@PathVariable String reference) {
        return orders.cancelOrder(reference);
    }
}
