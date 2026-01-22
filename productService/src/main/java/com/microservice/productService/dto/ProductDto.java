package com.microservice.productService.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductDto {
    private Long id;
    private String name;
    private String description;
    private String skuCode;
    private int quantity;
    private double price;

    public ProductDto(String name, String skuCode, String description, int quantity, double price) {
    }
}
