package com.microservice.productService.controller;


import com.microservice.productService.dto.ProductAvailabilityResponseDto;
import com.microservice.productService.dto.ProductDto;
import com.microservice.productService.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping("/all")
    public List<ProductDto>  testALlProducts() {
        return productService.findAllData();
    }

    //    @GetMapping("/{id}")
//    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long id) {
//        ProductDTO productDTO = productService.getProductById(id);
//        return ResponseEntity.ok(productDTO);
//    }



    @PostMapping
    public ResponseEntity<ProductDto> createProduct(@RequestBody ProductDto productDTO) {
        ProductDto createdProduct = productService.createProduct(productDTO);
        return ResponseEntity.ok(createdProduct);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(@PathVariable Long id, @RequestBody ProductDto productDTO) {
        ProductDto updatedProduct = productService.updateProduct(id, productDTO);
        return ResponseEntity.ok(updatedProduct);
    }


    @PostMapping("/availability")
    public ResponseEntity<ProductAvailabilityResponseDto> checkProductAvailability(@RequestBody List<ProductDto> products) {
        ProductAvailabilityResponseDto availabilityList = productService.checkProductAvailability(products);
        ResponseEntity<ProductAvailabilityResponseDto> availabilityResponse =  ResponseEntity.status(HttpStatus.OK).body(availabilityList);
        return availabilityResponse;
    }
}
