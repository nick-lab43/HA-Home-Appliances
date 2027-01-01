package com.ha.api.order;

import com.ha.api.product.Product;
import com.ha.api.product.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
public class OrderService {
    private final ProductRepository products;
    private final CustomerOrderRepository orders;

    public OrderService(ProductRepository products, CustomerOrderRepository orders) {
        this.products = products;
        this.orders = orders;
    }

    @Transactional
    public OrderResponse placeOrder(OrderRequest request) {
        Set<Long> productIds = new HashSet<>();
        for (OrderRequest.OrderItemRequest item : request.items()) {
            if (!productIds.add(item.productId())) {
                throw new InvalidOrderException("A product may only appear once in an order.");
            }
        }

        var orderLines = new java.util.ArrayList<OrderItem>();
        BigDecimal total = BigDecimal.ZERO;
        for (OrderRequest.OrderItemRequest requested : request.items().stream()
                .sorted(java.util.Comparator.comparing(OrderRequest.OrderItemRequest::productId)).toList()) {
            Product product = products.findByIdForUpdate(requested.productId())
                    .orElseThrow(() -> new InvalidOrderException(
                            "Product " + requested.productId() + " is unavailable."));
            if (!Boolean.TRUE.equals(product.getActive())) {
                throw new InvalidOrderException(product.getName() + " is no longer available.");
            }
            if (product.getStock() < requested.quantity()) {
                throw new InsufficientStockException(product.getName(),
                        product.getStock(), requested.quantity());
            }
            BigDecimal unitPrice = product.getPrice();
            OrderItem line = new OrderItem(product.getId(), product.getSku(),
                    product.getName(), unitPrice, requested.quantity());
            orderLines.add(line);
            total = total.add(line.getLineTotal());
            product.decreaseStock(requested.quantity());
        }

        String reference = "HA-" + UUID.randomUUID().toString()
                .replace("-", "").substring(0, 12).toUpperCase();
        CustomerOrder order = new CustomerOrder(reference, request, total);
        orderLines.forEach(order::addItem);
        CustomerOrder saved = orders.save(order);
        return toResponse(saved);
    }

    @Transactional
    public OrderResponse cancelOrder(String reference) {
        CustomerOrder order = orders.findByReferenceForUpdate(reference)
                .orElseThrow(() -> new OrderNotFoundException(reference));
        order.cancel();

        for (OrderItem item : order.getItems()) {
            Product product = products.findByIdForUpdate(item.getProductId())
                    .orElseThrow(() -> new InvalidOrderException(
                            "Cannot restore stock because product " + item.getProductId() + " no longer exists."));
            product.restoreStock(item.getQuantity());
        }
        return toResponse(order);
    }

    private OrderResponse toResponse(CustomerOrder order) {
        return new OrderResponse(order.getOrderReference(), order.getStatus(),
                order.getTotal(), order.getCreatedAt(),
                order.getItems().stream().map(item -> new OrderResponse.Item(
                        item.getProductId(), item.getSku(), item.getProductName(),
                        item.getUnitPrice(), item.getQuantity(), item.getLineTotal())).toList());
    }
}
