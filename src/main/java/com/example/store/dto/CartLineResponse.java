package com.example.store.dto;

public record CartLineResponse(
        int ordinal,
        String productId,
        String title,
        int quantity,
        String unitPrice,
        String lineTotal
) {}
