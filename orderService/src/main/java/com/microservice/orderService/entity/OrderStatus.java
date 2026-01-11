package com.microservice.orderService.entity;

public enum OrderStatus {
    ORDER_CANCELED("Order Canceled"),
    ORDER_PENDING("Order Pending"),
    ORDER_IN_PROCESSING("Order In Processing"),
    ORDER_PLACED("Order Placed"),
    ORDER_COMPLETED("Order Completed"),
    ORDER_DELIVERED("Order Delivered");

    private final String value;

    OrderStatus(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return value;
    }
}
