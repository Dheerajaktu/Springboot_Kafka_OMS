package com.microservice.orderService.kafka;


import com.microservice.orderService.dto.OrderDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class OrderProducer {

    private static final String ORDER_PLACED_TOPIC = "order_placed";
    private static final String ORDER_CANCELLED_TOPIC = "order_cancelled";

    @Autowired
    private KafkaTemplate<String, OrderDto> kafkaTemplate;

    public void sendOrderEvent(OrderDto orderDto, String eventType) {

        if(orderDto == null || orderDto.getId() == null) {
            log.error("Order Event is null cannot send order event");
            return;
        }

        String topic = eventType.equalsIgnoreCase("cancelled") ? ORDER_CANCELLED_TOPIC : ORDER_PLACED_TOPIC;
        Long orderId = orderDto.getId();
        try{
            log.info("Sending '{}' event for order ID: {}", eventType, orderId);
            kafkaTemplate.send(topic, orderDto);
            log.info("'{}' event sent successfully for order ID: {}", eventType, orderId);


        }catch (Exception e){
            log.error("Failed to send '{}' event for order ID: {}. Error: {}", eventType, orderId, e.getMessage());
        }

    }
}



/* More Improved code below : commented as of now */
//@Slf4j
//@Service
//public class OrderProducer {
//
//    private static final String ORDER_PLACED_TOPIC = "order_placed";
//    private static final String ORDER_CANCELLED_TOPIC = "order_cancelled";
//
//    @Autowired
//    private KafkaTemplate<String, OrderDto> kafkaTemplate;
//
//    // Enum to avoid string comparison
//    public enum OrderEventType {
//        PLACED,
//        CANCELLED
//    }
//
//    /**
//     * Sends OrderDto event to Kafka asynchronously with retry-safe callback
//     */
//    public void sendOrderEvent(OrderDto orderDto, OrderEventType eventType) {
//        if (orderDto == null || orderDto.getId() == null) {
//            log.warn("Cannot send event, orderDto or ID is null");
//            return;
//        }
//
//        String topic = eventType == OrderEventType.CANCELLED ? ORDER_CANCELLED_TOPIC : ORDER_PLACED_TOPIC;
//        Long orderId = orderDto.getId();
//
//        try {
//            log.info("Sending '{}' event for order ID: {}", eventType, orderId);
//
//            ListenableFuture<SendResult<String, OrderDto>> future = kafkaTemplate.send(topic, orderDto);
//
//            // Async callback to confirm success/failure
//            future.addCallback(new ListenableFutureCallback<>() {
//                @Override
//                public void onSuccess(SendResult<String, OrderDto> result) {
//                    log.info("'{}' event sent successfully for order ID: {}. Partition: {}, Offset: {}",
//                            eventType,
//                            orderId,
//                            result.getRecordMetadata().partition(),
//                            result.getRecordMetadata().offset());
//                }
//
//                @Override
//                public void onFailure(Throwable ex) {
//                    log.error("Failed to send '{}' event for order ID: {}. Error: {}", eventType, orderId, ex.getMessage(), ex);
//                    // TODO: Optional -> push to DLQ or retry mechanism
//                }
//            });
//
//        } catch (Exception e) {
//            log.error("Unexpected exception while sending '{}' event for order ID: {}. Error: {}", eventType, orderId, e.getMessage(), e);
//        }
//    }
//}