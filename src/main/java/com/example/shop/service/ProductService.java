package com.example.shop.service;

import com.example.shop.DTO.ProductRequest;
import com.example.shop.entity.Product;
import com.example.shop.repository.ProductRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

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

        return productRepository.save(product);
    }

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
    }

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

        return productRepository.save(product);
    }

    public Product restoreProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Product not found."));

        product.setActive(true);

        return productRepository.save(product);
    }
}