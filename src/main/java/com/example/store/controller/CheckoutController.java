package com.example.store.controller;

import com.example.store.dto.CheckoutResponse;
import com.example.store.model.Session;
import com.example.store.service.CheckoutService;
import com.example.store.web.SessionInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class CheckoutController {

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    private Session session(HttpServletRequest req) {
        return (Session) req.getAttribute(SessionInterceptor.ATTR_SESSION);
    }

    @PostMapping("/checkout")
    public CheckoutResponse checkout(HttpServletRequest req) {
        return checkoutService.checkout(session(req));
    }
}
