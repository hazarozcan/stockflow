package stockflow.order;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.RestController;

import stockflow.order.dto.OrderResponse;

@RestController
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;

    }

    @PostMapping("/orders")
    public ResponseEntity<Void> createOrderController() {

        Order order = orderService.createOrder();
        URI location = URI.create("/orders/" + order.getId());

        return ResponseEntity.created(location).build();
    }
    @GetMapping("/orders/{orderId}")
    public ResponseEntity<OrderResponse> getOrderDetailsController(@PathVariable Long orderId){

        OrderResponse orderResponse = orderService.getOrderDetails(orderId);
        return ResponseEntity.ok(orderResponse);


    }

}
