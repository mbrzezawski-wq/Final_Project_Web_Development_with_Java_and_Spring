package com.example.store.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product {
    @Id
    private String id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private int available;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal price;

    @Version
    private long version;

    protected Product() {}

    public Product(String id, String title, int available, BigDecimal price) {
        this.id = id;
        this.title = title;
        this.available = available;
        this.price = price;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public int getAvailable() { return available; }
    public BigDecimal getPrice() { return price; }

    public void decrease(int qty) { this.available -= qty; }
    public void increase(int qty) { this.available += qty; }
}
