package com.microservice.productService.bootstrap;


import com.microservice.productService.entity.ProductEntity;
import com.microservice.productService.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataLoader implements CommandLineRunner {

    private final ProductRepository productRepository;

    public DataLoader(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("======>>>Loading data into MySql Docker using Data Loader.........!!!!");
        productRepository.saveAll(List.of(
                new ProductEntity(null, "Samsung Refrigerator", "samref002", "Double door refrigerator", 5, 45000.0),
                new ProductEntity(null, "Sony LED TV", "sonytv003", "55 inch 4K LED TV", 8, 60000.0),
                new ProductEntity(null, "Apple iPhone", "iph13pm005", "iPhone 13 Pro Max", 20, 120000.0),
                new ProductEntity(null, "Bose Headphones", "bosehd006", "Noise-cancelling over-ear headphones", 15, 25000.0),
                new ProductEntity(null, "Canon DSLR Camera", "candlr007", "24.1 MP DSLR camera", 12, 50000.0),
                new ProductEntity(null, "Nikon Binoculars", "nikbin008", "10x50 waterproof binoculars", 9, 20000.0),
                new ProductEntity(null, "Philips Air Fryer", "phlaf009", "Rapid air technology air fryer", 10, 10000.0),
                new ProductEntity(null, "Samsung Galaxy Watch", "samgaw010", "Smartwatch with fitness tracking", 25, 30000.0),
                new ProductEntity(null, "Dell Monitor", "delmon011", "27 inch 4K Ultra HD monitor", 18, 35000.0)
        ));
    }


}
