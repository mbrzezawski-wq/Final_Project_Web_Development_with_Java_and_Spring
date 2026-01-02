package com.example.store.dto;

public record OrderSummaryResponse(String orderId, String date, String total, String status) {}
