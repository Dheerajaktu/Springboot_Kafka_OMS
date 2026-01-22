package com.microservice.productService.repository;

import com.microservice.productService.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import javax.swing.text.html.Option;
import java.util.Optional;


@Repository
public interface ProductRepository extends JpaRepository<ProductEntity, Long> {

     Optional <ProductEntity>findBySkuCode(String skuCode);

}
