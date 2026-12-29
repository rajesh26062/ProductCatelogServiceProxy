package com.example.ProductCatelogServiceProxy.Srevices;

import com.example.ProductCatelogServiceProxy.Clients.FakeStore.Client.FakeStoreApiClient;
import com.example.ProductCatelogServiceProxy.Clients.FakeStore.Dtos.FakeStoreProductDto;
import com.example.ProductCatelogServiceProxy.Clients.FakeStore.Dtos.FakeStoreRatingDto;
import com.example.ProductCatelogServiceProxy.DTO.ProductCreateRequest;
import com.example.ProductCatelogServiceProxy.DTO.ProductPatchRequest;
import com.example.ProductCatelogServiceProxy.DTO.RatingDTO;
import com.example.ProductCatelogServiceProxy.Models.Category;
import com.example.ProductCatelogServiceProxy.Models.Product;

import java.util.List;

public class FakeStoreProductService implements iProductService {
    private final FakeStoreApiClient fakeStoreApiClient;

    public FakeStoreProductService(FakeStoreApiClient fakeStoreApiClient) {
        this.fakeStoreApiClient = fakeStoreApiClient;
    }

    @Override
    public List<Product> getAllProducts() {
        return fakeStoreApiClient.getAllProducts().stream().map(this::toProduct).toList();
    }

    @Override
    public Product getProductById(Long productId) {
        return toProduct(fakeStoreApiClient.getProductById(productId));
    }

    @Override
    public Product addProduct(ProductCreateRequest request) {
        return toProduct(fakeStoreApiClient.addProduct(toFakeStoreProduct(request)));
    }

    @Override
    public Product updateProduct(Long id, ProductPatchRequest request) {
        return toProduct(fakeStoreApiClient.updateProduct(id, toFakeStoreProduct(request)));
    }

    private Product toProduct(FakeStoreProductDto source) {
        Product product = new Product();
        product.setId(source.getId());
        product.setTitle(source.getTitle());
        product.setDescription(source.getDescription());
        product.setPrice(source.getPrice());
        product.setImageUrl(source.getImageUrl());
        if (source.getCategory() != null) {
            Category category = new Category();
            category.setName(source.getCategory());
            product.setCategory(category);
        }
        FakeStoreRatingDto rating = source.getRating();
        if (rating != null) {
            product.setRating(new RatingDTO(rating.getRate(), rating.getCount()));
        }
        return product;
    }

    private FakeStoreProductDto toFakeStoreProduct(ProductCreateRequest request) {
        FakeStoreProductDto product = new FakeStoreProductDto();
        product.setTitle(request.title());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setImageUrl(request.imageUrl());
        product.setCategory(request.category());
        return product;
    }

    private FakeStoreProductDto toFakeStoreProduct(ProductPatchRequest request) {
        FakeStoreProductDto product = new FakeStoreProductDto();
        product.setTitle(request.title());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setImageUrl(request.imageUrl());
        product.setCategory(request.category());
        return product;
    }
}
