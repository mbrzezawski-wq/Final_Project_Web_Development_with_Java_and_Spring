package com.example.store.dto;

public record CheckoutResponse(String orderId, String total, String status) {}
