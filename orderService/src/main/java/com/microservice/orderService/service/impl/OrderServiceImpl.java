package com.microservice.orderService.service.impl;


import com.microservice.orderService.dto.OrderDto;
import com.microservice.orderService.dto.OrderItemDto;
import com.microservice.orderService.dto.OrderResponse;
import com.microservice.orderService.dto.ProductAvailability;
import com.microservice.orderService.entity.OrderEntity;
import com.microservice.orderService.entity.OrderItemEntity;
import com.microservice.orderService.entity.OrderStatus;
import com.microservice.orderService.kafka.OrderProducer;
import com.microservice.orderService.repository.OrderRepository;
import com.microservice.orderService.service.OrderService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


@Service
public class OrderServiceImpl  implements OrderService {


    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderProducer orderProducer;


    @Override
    public List<OrderDto> getAllOrders() {
        return orderRepository.findAll().stream().map(this::convertToDto).collect(Collectors.toList());
    }


    @Override
    public OrderDto getOrderById(Long orderId){
        OrderEntity order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("Order not found"));
        return convertToDto(order);
    }


    @Override
    @Transactional
    public OrderResponse createNewOrder(OrderDto orderDto) {
        /* converting from DTO to Entity */
        OrderEntity orderEntity = convertToEntity(orderDto);
        OrderEntity finalOrder = orderEntity;

        List<OrderItemEntity>  OrderItemEntityList = orderDto.getOrderItems().stream()
                .map(itemDto ->{
                    OrderItemEntity orderItemEntity = new OrderItemEntity();
                    orderItemEntity.setProductId(itemDto.getSkuCode());
                    orderItemEntity.setProductName(itemDto.getProductName());
                    orderItemEntity.setQuantity(itemDto.getQuantity());
                    orderItemEntity.setPrice(itemDto.getPrice());
                    orderItemEntity.setOrder(finalOrder);
                    return orderItemEntity;
                }).collect(Collectors.toList());


        orderEntity.setOrderItems(OrderItemEntityList);
        orderEntity.setOrderStatus(OrderStatus.ORDER_PLACED.name());

        return OrderResponse.builder()
                .orderId(orderEntity.getId())
                .status("ORDER PLACED")
                .build();
    }

    @Override
    public OrderDto updateOrderById(Long id, OrderDto orderDto){
        OrderEntity order = orderRepository.findById(id).orElseThrow(() -> new RuntimeException("Order not found"));
        order.setTotalPrice(orderDto.getTotalPrice());
        order.setOrderDate(orderDto.getOrderDate());

        order.getOrderItems().clear();
        order.getOrderItems().addAll(orderDto.getOrderItems().stream()
                .map(this::convertToEntity)
                .collect(Collectors.toList()));

        order = orderRepository.save(order);
        return convertToDto(order);
    }


    @Override
    public String deleteOrder(Long id) {
        orderRepository.deleteById(id);
        return "Order deleted";
    }


    @Transactional
    @Override
    public OrderResponse cancelOrder(Long orderId) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + orderId));

        if(!order.getOrderStatus().equals("ORDER_CANCELLED")){
            order.setOrderStatus("Order Cancelled");
            orderRepository.save(order);
        }

        OrderDto orderDto = new OrderDto();
        orderDto.setId(order.getId());
        orderDto.setTotalPrice(order.getTotalPrice());
        orderDto.setOrderDate(order.getOrderDate());
        orderDto.setOrderItems(order.getOrderItems().stream()
                .map(item -> new OrderItemDto(item.getProductId(), item.getQuantity()))  // Assuming constructor or converter for OrderItemDto
                .collect(Collectors.toList()));

        orderProducer.sendOrderEvent(orderDto, "cancelled");  // Send cancellation event with full order data
        return new OrderResponse(order);  // Return updated order response
    }



    /**
     * Checks if the product is available based on the SKU code and availability list.
     *
     * @param skuCode          The SKU code of the product.
     * @param availabilityList The list of product availability.
     * @return true if the product is available; otherwise false.
     */
    @Override
    public boolean isProductAvailable(String skuCode, List<ProductAvailability> availabilityList) {
        return availabilityList.stream()
                .anyMatch(availability -> availability.getSkuCode().equals(skuCode) && availability.isAvailable());
    }


     private OrderDto convertToDto(OrderEntity orderEntity){
        return OrderDto.
                builder()
                .id(orderEntity.getId())
                .totalPrice(orderEntity.getTotalPrice())
                .orderDate(orderEntity.getOrderDate())
                .orderItems(orderEntity.getOrderItems().stream().map(this::convertToDto).collect(Collectors.toList()))
                .build();

     }

    private OrderItemDto convertToDto(OrderItemEntity orderItemEntity){
        return OrderItemDto
                .builder()
                .id(orderItemEntity.getId())
                .skuCode(orderItemEntity.getProductId())
                .productName(orderItemEntity.getProductName())
                .quantity(orderItemEntity.getQuantity())
                .price(orderItemEntity.getPrice())
                .build();

    }

    private OrderEntity convertToEntity(OrderDto orderDto) {
        return OrderEntity.builder()
                .totalPrice(orderDto.getTotalPrice())
                .orderDate(orderDto.getOrderDate())
                .orderItems(orderDto.getOrderItems().stream().map(this::convertToEntity).collect(Collectors.toList()))
                .build();
    }

    private OrderItemEntity convertToEntity(OrderItemDto orderItemDto) {
        return OrderItemEntity.builder()
                .productId(orderItemDto.getSkuCode())
                .productName(orderItemDto.getProductName())
                .quantity(orderItemDto.getQuantity())
                .price(orderItemDto.getPrice())
                .build();
    }


}
