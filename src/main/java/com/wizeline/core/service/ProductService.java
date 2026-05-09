package com.wizeline.core.service;

import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

import com.wizeline.core.entity.ProductEntity;
import com.wizeline.core.repository.ProductRepository;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository repository;

    public List<ProductEntity> findAll() { return repository.findAll(); }
    public ProductEntity findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Not found: " + id));
    }
    public ProductEntity save(ProductEntity product) { return repository.save(product); }
    public void delete(Long id) { repository.deleteById(id); }
}
