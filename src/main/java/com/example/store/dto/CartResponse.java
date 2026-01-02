package com.example.store.dto;

import java.util.List;

public record CartResponse(List<CartLineResponse> items, String subtotal) {}
