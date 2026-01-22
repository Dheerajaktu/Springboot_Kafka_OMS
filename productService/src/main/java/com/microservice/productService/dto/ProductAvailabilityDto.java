package com.microservice.productService.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProductAvailabilityDto {
    private String skuCode;
    private boolean isAvailable;
}
