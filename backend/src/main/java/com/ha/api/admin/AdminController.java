package com.ha.api.admin;

import com.ha.api.order.CustomerOrderRepository;
import com.ha.api.product.ProductRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final CustomerOrderRepository orders;
    private final ProductRepository products;

    public AdminController(CustomerOrderRepository orders, ProductRepository products) {
        this.orders = orders;
        this.products = products;
    }

    @GetMapping("/me")
    public AdminIdentity me(java.security.Principal principal) {
        return new AdminIdentity(principal.getName(), "ADMIN");
    }

    @GetMapping("/dashboard")
    public AdminDashboardResponse dashboard() {
        long lowStock = products.findAll().stream()
                .filter(p -> Boolean.TRUE.equals(p.getActive()))
                .filter(p -> p.getStock() <= 5)
                .count();
        return new AdminDashboardResponse(
                orders.count(),
                orders.countByStatus("PLACED"),
                orders.countByStatus("CANCELLED"),
                orders.sumPlacedOrderTotals(),
                products.count(),
                lowStock
        );
    }

    @GetMapping("/orders")
    @Transactional(readOnly = true)
    public List<AdminOrderResponse> listOrders() {
        return orders.findAllByOrderByCreatedAtDesc().stream().map(order ->
                new AdminOrderResponse(
                        order.getOrderReference(), order.getStatus(),
                        order.getCustomerName(), order.getCustomerEmail(),
                        order.getCustomerPhone(), order.getDeliveryAddress(),
                        order.getPaymentMethod(), order.getTotal(), order.getCreatedAt(),
                        order.getItems().stream().map(item -> new AdminOrderResponse.Item(
                                item.getProductId(), item.getSku(), item.getProductName(),
                                item.getUnitPrice(), item.getQuantity(), item.getLineTotal()
                        )).toList()
                )).toList();
    }

    public record AdminIdentity(String username, String role) {}
}
