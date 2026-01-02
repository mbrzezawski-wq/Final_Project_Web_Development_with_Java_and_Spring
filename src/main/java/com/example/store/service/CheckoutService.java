package com.example.store.service;

import com.example.store.dto.CheckoutResponse;
import com.example.store.error.ConflictException;
import com.example.store.error.NotFoundException;
import com.example.store.model.*;
import com.example.store.repo.CartItemRepository;
import com.example.store.repo.OrderRepository;
import com.example.store.repo.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CheckoutService {

    private final CartItemRepository cartRepo;
    private final ProductRepository productRepo;
    private final OrderRepository orderRepo;

    public CheckoutService(CartItemRepository cartRepo, ProductRepository productRepo, OrderRepository orderRepo) {
        this.cartRepo = cartRepo;
        this.productRepo = productRepo;
        this.orderRepo = orderRepo;
    }

    @Transactional
    public CheckoutResponse checkout(Session session) {
        List<CartItem> cart = cartRepo.findBySessionOrderByCreatedAtAscIdAsc(session);
        if (cart.isEmpty()) throw new ConflictException("Cart is empty");

        List<String> ids = cart.stream().map(CartItem::getProductId).distinct().toList();
        List<Product> lockedProducts = productRepo.findAllByIdInForUpdate(ids);

        Map<String, Product> productMap = lockedProducts.stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        for (CartItem ci : cart) {
            Product p = productMap.get(ci.getProductId());
            if (p == null) throw new NotFoundException("Product not found: " + ci.getProductId());

            if (p.getAvailable() < ci.getQuantity()) {
                throw new ConflictException("Not enough stock for: " + p.getTitle());
            }

            if (p.getPrice().compareTo(ci.getUnitPriceSnapshot()) != 0) {
                throw new ConflictException("Price changed for: " + p.getTitle());
            }
        }

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem ci : cart) {
            total = total.add(ci.getUnitPriceSnapshot().multiply(BigDecimal.valueOf(ci.getQuantity())));
        }

        for (CartItem ci : cart) {
            Product p = productMap.get(ci.getProductId());
            p.decrease(ci.getQuantity());
        }
        productRepo.saveAll(lockedProducts);

        String orderId = UUID.randomUUID().toString();
        Order order = new Order(orderId, session.getUser(), total, "CONFIRMED");

        for (CartItem ci : cart) {
            order.addItem(new OrderItem(order, ci.getProductId(), ci.getTitleSnapshot(), ci.getUnitPriceSnapshot(), ci.getQuantity()));
        }
        orderRepo.save(order);

        cartRepo.deleteBySession(session);

        return new CheckoutResponse(orderId, total.toPlainString(), "CONFIRMED");
    }
}
