package com.example.store.controller;

import com.example.store.dto.*;
import com.example.store.model.Session;
import com.example.store.service.CartService;
import com.example.store.web.SessionInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    private Session session(HttpServletRequest req) {
        return (Session) req.getAttribute(SessionInterceptor.ATTR_SESSION);
    }

    @PostMapping("/items")
    public ResponseEntity<?> add(@Valid @RequestBody AddCartItemRequest body, HttpServletRequest req) {
        cartService.addItem(session(req), body.id(), body.quantity());
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public CartResponse view(HttpServletRequest req) {
        return cartService.view(session(req));
    }

    @DeleteMapping("/items/{ordinal}")
    public ResponseEntity<?> remove(@PathVariable("ordinal") int ordinal, HttpServletRequest req) {
        cartService.removeByOrdinal(session(req), ordinal);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/items/{ordinal}")
    public ResponseEntity<?> update(
            @PathVariable("ordinal") int ordinal,
            @Valid @RequestBody UpdateCartItemRequest body,
            HttpServletRequest req
    ) {
        cartService.updateQuantityByOrdinal(session(req), ordinal, body.quantity());
        return ResponseEntity.ok().build();
    }
}
