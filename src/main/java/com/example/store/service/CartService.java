package com.example.store.service;

import com.example.store.dto.*;
import com.example.store.error.*;
import com.example.store.model.*;
import com.example.store.repo.CartItemRepository;
import com.example.store.repo.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CartService {

    private final CartItemRepository cartRepo;
    private final ProductRepository productRepo;

    public CartService(CartItemRepository cartRepo, ProductRepository productRepo) {
        this.cartRepo = cartRepo;
        this.productRepo = productRepo;
    }

    @Transactional
    public void addItem(Session session, String productId, int quantity) {
        if (quantity <= 0) throw new BadRequestException("Quantity must be >= 1");

        Product p = productRepo.findById(productId).orElseThrow(() -> new NotFoundException("Product not found"));
        if (p.getAvailable() < quantity) throw new ConflictException("Not enough items in store");

        CartItem item = cartRepo.findBySessionAndProductId(session, productId).orElse(null);
        if (item == null) {
            cartRepo.save(new CartItem(session, productId, p.getTitle(), p.getPrice(), quantity));
        } else {
            int newQty = item.getQuantity() + quantity;
            if (p.getAvailable() < newQty) throw new ConflictException("Not enough items in store");
            item.setQuantity(newQty);

            item.setTitleSnapshot(p.getTitle());
            item.setUnitPriceSnapshot(p.getPrice());
            cartRepo.save(item);
        }
    }

    public CartResponse view(Session session) {
        List<CartItem> items = cartRepo.findBySessionOrderByCreatedAtAscIdAsc(session);

        BigDecimal subtotal = BigDecimal.ZERO;
        int ordinal = 1;

        var lines = new java.util.ArrayList<CartLineResponse>();
        for (CartItem ci : items) {
            BigDecimal unit = ci.getUnitPriceSnapshot();
            BigDecimal lineTotal = unit.multiply(BigDecimal.valueOf(ci.getQuantity()));
            subtotal = subtotal.add(lineTotal);

            lines.add(new CartLineResponse(
                    ordinal++,
                    ci.getProductId(),
                    ci.getTitleSnapshot(),
                    ci.getQuantity(),
                    unit.toPlainString(),
                    lineTotal.toPlainString()
            ));
        }

        return new CartResponse(lines, subtotal.toPlainString());
    }

    @Transactional
    public void removeByOrdinal(Session session, int ordinal) {
        CartItem item = getItemByOrdinal(session, ordinal);
        cartRepo.delete(item);
    }

    @Transactional
    public void updateQuantityByOrdinal(Session session, int ordinal, int quantity) {
        if (quantity <= 0) throw new BadRequestException("Quantity must be >= 1");

        CartItem item = getItemByOrdinal(session, ordinal);
        Product p = productRepo.findById(item.getProductId()).orElseThrow(() -> new NotFoundException("Product not found"));
        if (p.getAvailable() < quantity) throw new ConflictException("Not enough items in store");

        item.setQuantity(quantity);

        item.setTitleSnapshot(p.getTitle());
        item.setUnitPriceSnapshot(p.getPrice());

        cartRepo.save(item);
    }

    private CartItem getItemByOrdinal(Session session, int ordinal) {
        List<CartItem> items = cartRepo.findBySessionOrderByCreatedAtAscIdAsc(session);
        if (ordinal < 1 || ordinal > items.size()) throw new NotFoundException("Cart item not found");
        return items.get(ordinal - 1);
    }
}
