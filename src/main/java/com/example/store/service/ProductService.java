package com.example.store.service;

import com.example.store.dto.ProductResponse;
import com.example.store.model.Product;
import com.example.store.repo.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepo;

    public ProductService(ProductRepository productRepo) {
        this.productRepo = productRepo;
    }

    public List<ProductResponse> list() {
        return productRepo.findAll().stream()
                .map(p -> new ProductResponse(p.getId(), p.getTitle(), p.getAvailable(), p.getPrice().toPlainString()))
                .toList();
    }

    public Product getByIdOrThrow(String id) {
        return productRepo.findById(id).orElseThrow(() -> new com.example.store.error.NotFoundException("Product not found"));
    }
}
