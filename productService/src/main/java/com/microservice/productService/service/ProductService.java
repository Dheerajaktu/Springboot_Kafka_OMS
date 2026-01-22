package com.microservice.productService.service;

import com.microservice.productService.dto.ProductAvailabilityResponseDto;
import com.microservice.productService.dto.ProductDto;
import com.microservice.productService.entity.ProductEntity;
import com.microservice.productService.repository.ProductRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


@Service
@Slf4j
public class ProductService {

    ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

//        public List<ProductDTO> getAllProducts() {
//            return productRepository.findAll().stream().map(this::convertToDTO).collect(Collectors.toList());
//        }
//
//        public ProductDTO getProductById(Long id) {
//            return productRepository.findById(id).map(this::convertToDTO).orElseThrow(() -> new ResourceNotFoundException("Product not found with id " + id));
//        }

    public ProductDto createProduct(ProductDto productDTO) {
        ProductEntity product = convertToEntity(productDTO);
        ProductEntity savedProduct = productRepository.save(product);
        log.info("Product created with SKU: {}", savedProduct.getSkuCode());
        return convertToDTO(savedProduct);
    }

    public List<ProductDto> findAllData(){
        return productRepository.findAll()
                .stream()
                .map(entity -> new ProductDto(
                        entity.getName(),
                        entity.getSkuCode(),
                        entity.getDescription(),
                        entity.getQuantity(),
                        entity.getPrice()
                ))
                .collect(Collectors.toList());
    }

    public ProductDto updateProduct(Long id, ProductDto productDTO) {
        ProductEntity existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id " + id));

        existingProduct.setName(productDTO.getName());
        existingProduct.setSkuCode(productDTO.getSkuCode());
        existingProduct.setDescription(productDTO.getDescription());
        existingProduct.setQuantity(productDTO.getQuantity());
        existingProduct.setPrice(productDTO.getPrice());

        ProductEntity updatedProduct = productRepository.save(existingProduct);
        log.info("Product updated with id {}", id);
        return convertToDTO(updatedProduct);
    }
//
//        public void deleteProduct(Long id) {
//            Product existingProduct = productRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Product not found with id " + id));
//            productRepository.delete(existingProduct);
//        }

    private ProductDto convertToDTO(ProductEntity product) {
        return new ProductDto(product.getId(), product.getName(), product.getSkuCode(), product.getDescription(), product.getQuantity(), product.getPrice());
    }

    private ProductEntity convertToEntity(ProductDto productDTO) {
        return new ProductEntity(productDTO.getId(), productDTO.getName(), productDTO.getSkuCode(), productDTO.getDescription(), productDTO.getQuantity(), productDTO.getPrice());
    }

    public ProductAvailabilityResponseDto checkProductAvailability(List<ProductDto> products) {
        List<String> unavailableSkus = new ArrayList<>();

        for (ProductDto dto : products) {
            ProductEntity product = productRepository.findBySkuCode(dto.getSkuCode())
                    .orElse(null);

            if (product == null || product.getQuantity() < dto.getQuantity()) {
                unavailableSkus.add(dto.getSkuCode());
            }
        }

        return new ProductAvailabilityResponseDto(
                unavailableSkus.isEmpty(),
                unavailableSkus
        );
    }

    public void reduceProductQuantity(String skuCode, int quantity) {
    }


    public void increaseProductQuantity(String skuCode, int quantity) {
    }

}