package com.eazecodes.ecommerce.payment;

import com.eazecodes.ecommerce.order.PurchaseOrder;
import com.eazecodes.ecommerce.user.User;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"customer_id", "idempotencyKey"}))
public class Payment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false) @JoinColumn(name = "customer_id")
    private User customer;

    @OneToOne(optional = false) @JoinColumn(name = "order_id", unique = true)
    private PurchaseOrder order;

    @Column(nullable = false, length = 255)
    private String idempotencyKey;

    @Column(nullable = false, length = 40)
    private String method;

    @Column(nullable = false, unique = true, length = 80)
    private String providerReference;

    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private PaymentStatus status;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public User getCustomer() { return customer; }
    public PurchaseOrder getOrder() { return order; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public String getMethod() { return method; }
    public String getProviderReference() { return providerReference; }
    public PaymentStatus getStatus() { return status; }
    public BigDecimal getAmount() { return amount; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCustomer(User value) { customer = value; }
    public void setOrder(PurchaseOrder value) { order = value; }
    public void setIdempotencyKey(String value) { idempotencyKey = value; }
    public void setMethod(String value) { method = value; }
    public void setProviderReference(String value) { providerReference = value; }
    public void setStatus(PaymentStatus value) { status = value; }
    public void setAmount(BigDecimal value) { amount = value; }
}
