package com.example.store.repo;

import com.example.store.model.CartItem;
import com.example.store.model.Session;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findBySessionOrderByCreatedAtAscIdAsc(Session session);
    Optional<CartItem> findBySessionAndProductId(Session session, String productId);
    void deleteBySession(Session session);
}
