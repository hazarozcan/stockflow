package stockflow.order;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import stockflow.order.dto.AddOrderItemRequest;
import stockflow.order.dto.OrderResponse;
import stockflow.order.dto.UpdateItemQuantityRequest;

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
    public ResponseEntity<OrderResponse> getOrderDetailsController(@PathVariable Long orderId) {

        OrderResponse orderResponse = orderService.getOrderDetails(orderId);
        return ResponseEntity.ok(orderResponse);

    }

    @PostMapping("/orders/{orderId}/items")
    public ResponseEntity<Void> addProductToOrderController(@PathVariable Long orderId,
            @Valid @RequestBody AddOrderItemRequest addOrderItemRequest) {

        orderService.addProductToOrder(orderId, addOrderItemRequest.barcode(), addOrderItemRequest.quantity());

        return ResponseEntity.noContent().build();

    }

    @PatchMapping("/orders/{orderId}/items/{itemId}/quantity")
    public ResponseEntity<Void> updateItemQuantityController(@PathVariable Long orderId, @PathVariable Long itemId,
            @Valid @RequestBody UpdateItemQuantityRequest updateItemQuantityRequest) {

        orderService.updateItemQuantity(orderId, itemId, updateItemQuantityRequest.quantity());
        return ResponseEntity.noContent().build();

    }

    @DeleteMapping("/orders/{orderId}/items/{itemId}")
    public ResponseEntity<Void> removeItemController(@PathVariable Long orderId, @PathVariable Long itemId) {
        orderService.removeItemService(orderId, itemId);
        return ResponseEntity.noContent().build();

    }

}
