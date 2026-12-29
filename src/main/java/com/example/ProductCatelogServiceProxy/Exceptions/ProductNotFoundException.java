package com.example.ProductCatelogServiceProxy.Exceptions;

public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(Long productId) {
        super("Product " + productId + " was not found");
    }
}
