package com.example.ProductCatelogServiceProxy.Controllers;

import com.example.ProductCatelogServiceProxy.DTO.ProductCreateRequest;
import com.example.ProductCatelogServiceProxy.DTO.ProductPatchRequest;
import com.example.ProductCatelogServiceProxy.DTO.ProductResponse;
import com.example.ProductCatelogServiceProxy.DTO.RatingDTO;
import com.example.ProductCatelogServiceProxy.Models.Product;
import com.example.ProductCatelogServiceProxy.Srevices.iProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
@Validated
public class ProductController {
    private final iProductService productService;

    public ProductController(iProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<ProductResponse> getAllProducts() {
        return productService.getAllProducts().stream().map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    public ProductResponse getProductById(@PathVariable @Positive Long id) {
        return toResponse(productService.getProductById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse addProduct(@Valid @RequestBody ProductCreateRequest request) {
        return toResponse(productService.addProduct(request));
    }

    @PatchMapping("/{id}")
    public ProductResponse updateProduct(@PathVariable @Positive Long id,
                                         @Valid @RequestBody ProductPatchRequest request) {
        if (request.title() == null && request.description() == null && request.price() == null
                && request.imageUrl() == null && request.category() == null) {
            throw new IllegalArgumentException("At least one product field is required for patch");
        }
        return toResponse(productService.updateProduct(id, request));
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getTitle(),
                product.getDescription(),
                product.getPrice(),
                product.getImageUrl(),
                product.getCategory() == null ? null : product.getCategory().getName(),
                product.getRating() == null ? null : new RatingDTO(
                        product.getRating().rate(), product.getRating().count()));
    }
}
