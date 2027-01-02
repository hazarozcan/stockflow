package stockflow.order;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import stockflow.exception.OrderNotFoundException;
import stockflow.exception.ProductNotAvailableException;
import stockflow.order.dto.OrderItemResponse;
import stockflow.order.dto.OrderResponse;
import stockflow.product.Product;

import stockflow.product.ProductService;
import stockflow.product.ProductStatus;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductService productService;

    public OrderService(OrderRepository orderRepository, ProductService productService) {
        this.orderRepository = orderRepository;
        this.productService = productService;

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

    @Transactional
    public void addProductToOrder(Long orderId, String barcode, int quantity) {

        Order order = getOrderById(orderId);
        Product product = productService.getProductByBarcode(barcode);
        order.addItem(product, quantity);

    }

    @Transactional
    public void updateItemQuantity(Long orderId, Long itemId, int newQuantity) {

        Order order = getOrderById(orderId);
        order.updateItemQuantity(itemId, newQuantity);
    }

    @Transactional
    public void removeItemService( Long orderId,Long itemId) {
        
        Order order = getOrderById(orderId);
        
        order.removeItem(itemId);
    }

    @Transactional
    public void confirmOrder(Long orderId){
      
        Order order = getOrderById(orderId);
        order.confirm();
    
        for (OrderItem items : order.getOrderItems()) {
            if (items.getProduct().getProductstatus() != ProductStatus.ACTIVE) {
                throw new ProductNotAvailableException();
            }
            items.getProduct().decreaseStock(items.getQuantity());
            
        }

    }

}
