package com.example.ProductCatelogServiceProxy.Srevices;

import com.example.ProductCatelogServiceProxy.DTO.ProductCreateRequest;
import com.example.ProductCatelogServiceProxy.DTO.ProductPatchRequest;
import com.example.ProductCatelogServiceProxy.Exceptions.ProductNotFoundException;
import com.example.ProductCatelogServiceProxy.Models.Category;
import com.example.ProductCatelogServiceProxy.Models.Product;
import com.example.ProductCatelogServiceProxy.Repositories.ProductRepo;

import java.util.List;

public class StorageProductService implements iProductService {
    private final ProductRepo productRepo;

    public StorageProductService(ProductRepo productRepo) {
        this.productRepo = productRepo;
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepo.findAll();
    }

    @Override
    public Product getProductById(Long productId) {
        return productRepo.findById(productId).orElseThrow(() -> new ProductNotFoundException(productId));
    }

    @Override
    public Product addProduct(ProductCreateRequest request) {
        Product product = new Product();
        applyCreateFields(product, request);
        return productRepo.save(product);
    }

    @Override
    public Product updateProduct(Long id, ProductPatchRequest request) {
        Product product = getProductById(id);
        if (request.title() != null) product.setTitle(request.title());
        if (request.description() != null) product.setDescription(request.description());
        if (request.price() != null) product.setPrice(request.price());
        if (request.imageUrl() != null) product.setImageUrl(request.imageUrl());
        if (request.category() != null) product.setCategory(category(request.category()));
        return productRepo.save(product);
    }

    private void applyCreateFields(Product product, ProductCreateRequest request) {
        product.setTitle(request.title());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setImageUrl(request.imageUrl());
        product.setCategory(category(request.category()));
    }

    private Category category(String name) {
        Category category = new Category();
        category.setName(name);
        return category;
    }
}
