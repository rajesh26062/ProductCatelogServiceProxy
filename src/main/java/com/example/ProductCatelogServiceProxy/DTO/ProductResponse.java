package com.example.ProductCatelogServiceProxy.DTO;

public record ProductResponse(
        Long id,
        String title,
        String description,
        Double price,
        String imageUrl,
        String category,
        RatingDTO rating
) {
}
