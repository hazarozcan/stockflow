package stockflow.order;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import stockflow.exception.OrderNotFoundException;
import stockflow.order.dto.OrderItemResponse;
import stockflow.order.dto.OrderResponse;
import stockflow.product.Product;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;

    }

    public Order createOrder() {

        Order order = new Order();
        return orderRepository.save(order);

    }

    public Order getOrderById(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        return order;

    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderDetails(Long orderId) {

        Order order = getOrderById(orderId);
        List<OrderItemResponse> list = new ArrayList<>();

        for (OrderItem orderItem : order.getOrderItems()) {

            Product product = orderItem.getProduct();

            OrderItemResponse orderItemResponse = new OrderItemResponse(
                    orderItem.getId(),
                    product.getBarcodenumber(),
                    product.getProductname(),
                    orderItem.getQuantity(),
                    orderItem.getUnitPrice());
            list.add(orderItemResponse);

        }
        OrderResponse orderResponse = new OrderResponse(
                orderId,
                order.getStatus(),
                order.getCreatedAt(),
                List.copyOf(list));
        return orderResponse;
    }

}
