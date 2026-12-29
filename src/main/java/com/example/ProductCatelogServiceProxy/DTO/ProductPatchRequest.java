package com.example.ProductCatelogServiceProxy.DTO;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;
import org.hibernate.validator.constraints.URL;

public record ProductPatchRequest(
        @Pattern(regexp = "(?s).*\\S.*", message = "title cannot be blank when supplied") String title,
        @Pattern(regexp = "(?s).*\\S.*", message = "description cannot be blank when supplied") String description,
        @DecimalMin(value = "0.0", inclusive = true, message = "price must be non-negative") Double price,
        @URL(message = "imageUrl must be a URL") String imageUrl,
        @Pattern(regexp = "(?s).*\\S.*", message = "category cannot be blank when supplied") String category
) {
}
