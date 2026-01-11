package com.microservice.orderService.controller;


import com.microservice.orderService.client.ProductServiceClient;
import com.microservice.orderService.dto.OrderDto;
import com.microservice.orderService.dto.OrderItemDto;
import com.microservice.orderService.dto.OrderResponse;
import com.microservice.orderService.dto.ProductAvailability;
import com.microservice.orderService.kafka.OrderProducer;
import com.microservice.orderService.repository.OrderRepository;
import com.microservice.orderService.service.OrderService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/order")
@Slf4j
public class OrderController {

    private final OrderService orderService;
    private final ProductServiceClient productServiceClient;
    private final OrderProducer orderProducer;


    public OrderController(OrderService orderService, ProductServiceClient productServiceClient, OrderProducer orderProducer){
        this.orderService = orderService;
        this.productServiceClient = productServiceClient;
        this.orderProducer = orderProducer;
    }


    @PostMapping("/create")
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderDto orderDto){
        try{

            /* Checking Available items with product service */
            List<ProductAvailability> availabilityList = productServiceClient.checkProductAvailability(orderDto.getOrderItems());

            /* Filter available product items based on the availability response */
            List<OrderItemDto> availableItems = orderDto.getOrderItems()
                    .stream()
                    .filter(item -> orderService.isProductAvailable(item.getSkuCode(), availabilityList))
                    .collect(Collectors.toList());

            /* Handle case if where no items available */
            if(availableItems.isEmpty()){
                log.warn("No items available in the order request.");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new OrderResponse("No items available in the order request."));
            }

            //Update order with available items only
            orderDto.setOrderItems(availableItems);

            /* Save Order in DB */
            OrderResponse orderResponse = orderService.createNewOrder(orderDto);
            if(orderResponse != null){
                log.info("Order placed successfully, sending 'Order Placed' event to KAFKA...");
                orderDto.setId(orderResponse.getOrderId());
                orderProducer.sendOrderEvent(orderDto, "placed");
            }

            return ResponseEntity.status(HttpStatus.CREATED).body(orderResponse);

        }catch (Exception e){
            log.error("Error while creating order", e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to create order");
        }

    }

    @PutMapping("/cancel/{id}")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable Long id) {
        try {
            OrderResponse orderResponse = orderService.cancelOrder(id);
            return ResponseEntity.ok(orderResponse);
        } catch (Exception e) {
            log.error("Error while cancelling order", e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to cancel order");
        }
    }

}
