package com.microservice.orderService.dto;


import com.microservice.orderService.entity.OrderEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponse {
    private Long orderId;
    private String status;

    // Constructor: for status
    public OrderResponse(String status) {
        this.status = status;
    }

    // Constructor: Order entity se response banane ke liye
    public OrderResponse(OrderEntity order) {
        this.orderId = order.getId();
        this.status = order.getOrderStatus().toString();
    }

    // Getters (IMPORTANT for JSON)
    public Long getOrderId() {
        return orderId;
    }

    public String getStatus() {
        return status;
    }

}
