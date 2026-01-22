package com.microservice.productService.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;



@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductAvailabilityResponseDto implements Serializable {
    private static final long serialVersionUID = 1l;
    List<ProductAvailabilityDto> productAvailabilityList;

    public ProductAvailabilityResponseDto(boolean empty, List<String> unavailableSkus) {
        this.productAvailabilityList = empty ? null : new ArrayList<ProductAvailabilityDto>();

    }
}
