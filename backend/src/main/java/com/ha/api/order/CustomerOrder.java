package com.ha.api.order;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customer_orders")
public class CustomerOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "order_reference", nullable = false, unique = true, length = 32)
    private String orderReference;
    @Column(name = "customer_name", nullable = false, length = 160)
    private String customerName;
    @Column(name = "customer_email", nullable = false, length = 254)
    private String customerEmail;
    @Column(name = "customer_phone", nullable = false, length = 40)
    private String customerPhone;
    @Column(name = "delivery_address", nullable = false, columnDefinition = "TEXT")
    private String deliveryAddress;
    @Column(name = "payment_method", nullable = false, length = 80)
    private String paymentMethod;
    @Column(nullable = false, length = 30)
    private String status;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;
    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    protected CustomerOrder() {}

    public CustomerOrder(String reference, OrderRequest request, BigDecimal total) {
        this.orderReference = reference;
        this.customerName = request.customerName().trim();
        this.customerEmail = request.customerEmail().trim().toLowerCase();
        this.customerPhone = request.customerPhone().trim();
        this.deliveryAddress = request.deliveryAddress().trim();
        this.paymentMethod = request.paymentMethod().trim();
        this.status = "PLACED";
        this.total = total;
        this.createdAt = OffsetDateTime.now();
    }

    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
    }

    public void cancel() {
        if (!"PLACED".equals(status)) {
            throw new InvalidOrderException("Only placed orders can be cancelled.");
        }
        status = "CANCELLED";
    }

    public Long getId() { return id; }
    public String getOrderReference() { return orderReference; }
    public String getCustomerName() { return customerName; }
    public String getCustomerEmail() { return customerEmail; }
    public String getCustomerPhone() { return customerPhone; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getStatus() { return status; }
    public BigDecimal getTotal() { return total; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public List<OrderItem> getItems() { return items; }
}
