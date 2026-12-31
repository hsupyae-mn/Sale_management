package com.example.shop.service;

import com.example.shop.DTO.ProductRequest;
import com.example.shop.entity.Product;
import com.example.shop.repository.ProductRepository;

import org.springframework.stereotype.Service;

import java.util.List;


import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ApplicationEventPublisher eventPublisher;

    public ProductService(
                ProductRepository productRepository,
                ApplicationEventPublisher eventPublisher) {

            this.productRepository = productRepository;
            this.eventPublisher = eventPublisher;
        }

        @Transactional
        public Product addProduct(ProductRequest request) {

        if (request.productName() == null ||
                request.productName().isBlank()) {
            throw new IllegalArgumentException("Product name is required.");
        }

        if (request.price() == null ||
                request.price().signum() < 0) {
            throw new IllegalArgumentException("Invalid product price.");
        }

        if (request.stockQuantity() == null ||
                request.stockQuantity() < 0) {
            throw new IllegalArgumentException("Invalid stock quantity.");
        }

        Product product = new Product();

        product.setProductName(request.productName());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());

        Product savedProduct = productRepository.save(product);

        eventPublisher.publishEvent(new ShopDataChangedEvent());

        return savedProduct;    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Product not found."));

        if (!product.isActive()) {
            throw new RuntimeException(
                    "This product is no longer available."
            );
        }

        return product;
    }


    public void deleteProduct(Long id) {

        Product product = getProductById(id);

        product.setActive(false);

        productRepository.save(product);

        eventPublisher.publishEvent(new ShopDataChangedEvent());    }

    public Product updateProduct(Long id, ProductRequest request) {

        Product product = getProductById(id);

        if (request.productName() == null ||
                request.productName().isBlank()) {
            throw new IllegalArgumentException("Product name is required.");
        }

        if (request.price() == null ||
                request.price().signum() < 0) {
            throw new IllegalArgumentException("Invalid product price.");
        }

        if (request.stockQuantity() == null ||
                request.stockQuantity() < 0) {
            throw new IllegalArgumentException("Invalid stock quantity.");
        }

        product.setProductName(request.productName());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());

        Product savedProduct = productRepository.save(product);

        eventPublisher.publishEvent(new ShopDataChangedEvent());

        return savedProduct;    }

    public Product restoreProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Product not found."));

        product.setActive(true);

        Product savedProduct = productRepository.save(product);

        eventPublisher.publishEvent(new ShopDataChangedEvent());

        return savedProduct;    }
}