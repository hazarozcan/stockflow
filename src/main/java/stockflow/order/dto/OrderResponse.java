package stockflow.order.dto;

import java.time.Instant;
import java.util.List;

import stockflow.order.OrderStatus;

public record OrderResponse(
    
    Long id,
    OrderStatus status,
    Instant createdAt,
    List<OrderItemResponse> orderItems

){}
    