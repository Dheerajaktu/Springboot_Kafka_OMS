package com.microservice.orderService.service;


import com.microservice.orderService.dto.OrderDto;
import com.microservice.orderService.dto.OrderResponse;
import com.microservice.orderService.dto.ProductAvailability;

import java.util.List;

public interface OrderService {

    List<OrderDto> getAllOrders();
    OrderDto getOrderById(Long id);

    OrderResponse createNewOrder(OrderDto orderDto);
    OrderDto updateOrderById(Long id, OrderDto orderDto);
    String deleteOrder(Long Id);

    OrderResponse cancelOrder(Long id);
    boolean isProductAvailable(String skuCode, List<ProductAvailability> availabilityList);


}
