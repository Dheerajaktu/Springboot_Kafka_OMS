package com.microservice.productService.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;

@Configuration
@EnableJpaRepositories(
        basePackages = "com.microservice.productService.repository"
)
public class DatasourceConfiguration {

    @Bean(name = "product-datasource")
    @Primary
    public DataSource dataSource() {

        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");
        dataSource.setUrl("jdbc:mysql://localhost:3307/Inventory_DB");
        //should encrypt
        dataSource.setUsername("");
        dataSource.setPassword("");
        System.out.println("======>>>DB Docker MySQL Connection........!!!!");
        return dataSource;

    }
}




//    @Bean(name = "productDataSource")
//    @Primary
//    @ConfigurationProperties(prefix = "product.datasource")
//    public DataSource dataSource() {
//        return DataSourceBuilder.create().build();
//    }
