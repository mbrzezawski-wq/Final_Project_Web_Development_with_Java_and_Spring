package com.example.store.service;

import com.example.store.dto.OrderSummaryResponse;
import com.example.store.model.Order;
import com.example.store.model.Session;
import com.example.store.repo.OrderRepository;
import org.springframework.stereotype.Service;

import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class OrderService {
    private final OrderRepository orderRepo;

    public OrderService(OrderRepository orderRepo) {
        this.orderRepo = orderRepo;
    }

    public List<OrderSummaryResponse> list(Session session) {
        DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

        return orderRepo.findByUserOrderByCreatedAtDesc(session.getUser()).stream()
                .map(o -> new OrderSummaryResponse(
                        o.getId(),
                        fmt.format(o.getCreatedAt().atOffset(ZoneOffset.UTC)),
                        o.getTotal().toPlainString(),
                        o.getStatus()
                ))
                .toList();
    }
}
