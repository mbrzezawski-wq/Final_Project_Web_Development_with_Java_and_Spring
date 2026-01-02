package com.example.store.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "sessions")
public class Session {
    @Id
    private String id; // UUID string

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private User user;

    @Column(nullable = false)
    private Instant expiresAt;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected Session() {}

    public Session(User user, Instant expiresAt) {
        this.id = UUID.randomUUID().toString();
        this.user = user;
        this.expiresAt = expiresAt;
    }

    public String getId() { return id; }
    public User getUser() { return user; }
    public Instant getExpiresAt() { return expiresAt; }

    public boolean isExpired(Instant now) { return !expiresAt.isAfter(now); }
    public void extendTo(Instant newExpiresAt) { this.expiresAt = newExpiresAt; }
}
