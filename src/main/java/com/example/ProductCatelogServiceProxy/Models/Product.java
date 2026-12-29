package com.example.ProductCatelogServiceProxy.Models;

import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Transient;
import com.example.ProductCatelogServiceProxy.DTO.RatingDTO;

@Getter
@Setter
@Entity
public class Product extends BaseModel {
    private String title;
    private String description;
    private Double price;
    private String imageUrl;

    @Transient
    private RatingDTO rating;

    @ManyToOne(cascade = CascadeType.ALL)
    private Category category;
}
