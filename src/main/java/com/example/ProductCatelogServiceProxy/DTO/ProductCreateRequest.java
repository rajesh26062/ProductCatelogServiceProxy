package com.example.ProductCatelogServiceProxy.DTO;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.URL;

public record ProductCreateRequest(
        @NotBlank(message = "title is required") String title,
        @NotBlank(message = "description is required") String description,
        @NotNull(message = "price is required") @DecimalMin(value = "0.0", inclusive = true, message = "price must be non-negative") Double price,
        @NotBlank(message = "imageUrl is required") @URL(message = "imageUrl must be a URL") String imageUrl,
        @NotBlank(message = "category is required") String category
) {
}
