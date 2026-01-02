package com.example.store.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "cart_items",
        uniqueConstraints = @UniqueConstraint(columnNames = {"session_id", "productId"}))
public class CartItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Session session;

    @Column(nullable = false)
    private String productId;

    @Column(nullable = false)
    private String titleSnapshot;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal unitPriceSnapshot;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected CartItem() {}

    public CartItem(Session session, String productId, String titleSnapshot, BigDecimal unitPriceSnapshot, int quantity) {
        this.session = session;
        this.productId = productId;
        this.titleSnapshot = titleSnapshot;
        this.unitPriceSnapshot = unitPriceSnapshot;
        this.quantity = quantity;
    }

    public Long getId() { return id; }
    public Session getSession() { return session; }
    public String getProductId() { return productId; }
    public String getTitleSnapshot() { return titleSnapshot; }
    public BigDecimal getUnitPriceSnapshot() { return unitPriceSnapshot; }
    public int getQuantity() { return quantity; }
    public Instant getCreatedAt() { return createdAt; }

    public void setQuantity(int q) { this.quantity = q; }
    public void setUnitPriceSnapshot(BigDecimal p) { this.unitPriceSnapshot = p; }
    public void setTitleSnapshot(String t) { this.titleSnapshot = t; }
}
