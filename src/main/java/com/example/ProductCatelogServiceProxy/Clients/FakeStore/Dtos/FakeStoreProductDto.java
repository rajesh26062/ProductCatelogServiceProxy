package com.example.ProductCatelogServiceProxy.Clients.FakeStore.Dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FakeStoreProductDto {
    private Long id;
    private String title;
    private String description;
    private Double price;
    @JsonProperty("image")
    private String imageUrl;
    private String category;
    private FakeStoreRatingDto rating;


}
