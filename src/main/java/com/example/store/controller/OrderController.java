package com.example.store.controller;

import com.example.store.dto.OrderSummaryResponse;
import com.example.store.model.Session;
import com.example.store.service.OrderService;
import com.example.store.web.SessionInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    private Session session(HttpServletRequest req) {
        return (Session) req.getAttribute(SessionInterceptor.ATTR_SESSION);
    }

    @GetMapping
    public List<OrderSummaryResponse> list(HttpServletRequest req) {
        return orderService.list(session(req));
    }
}
