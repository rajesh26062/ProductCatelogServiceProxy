package com.example.ProductCatelogServiceProxy.Srevices;

import com.example.ProductCatelogServiceProxy.DTO.ProductCreateRequest;
import com.example.ProductCatelogServiceProxy.DTO.ProductPatchRequest;
import com.example.ProductCatelogServiceProxy.Models.Product;

import java.util.List;

public interface iProductService {
    List<Product> getAllProducts();

    Product getProductById(Long productId);

    Product addProduct(ProductCreateRequest request);

    Product updateProduct(Long id, ProductPatchRequest request);
}
