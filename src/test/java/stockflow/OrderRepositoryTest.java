package stockflow;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import stockflow.order.Order;
import stockflow.order.OrderItem;
import stockflow.order.OrderRepository;
import stockflow.product.Product;
import stockflow.product.ProductRepository;


@SpringBootTest
@ActiveProfiles("test")
public class OrderRepositoryTest {

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private OrderRepository orderRepository;

    @Transactional
    @Test
    void saveOrderWithItemsTest() {
        
        Order order = new Order();

        Product product = new Product(
            "Logitech Mouse", 
            "89579456", 
            new BigDecimal("100.00"), 
            new BigDecimal("150.00"),
            10);
        
        productRepository.save(product);
        order.addItem(product, 2);
        orderRepository.saveAndFlush(order);
        entityManager.clear();
            
        Optional<Order> recallOrder = orderRepository.findById(order.getId());
        order = recallOrder.orElseThrow();
        assertEquals(1,order.getOrderItems().size());
        OrderItem item = order.getOrderItems().get(0);
        assertEquals(2,item.getQuantity());
        assertEquals(product.getId(), item.getProduct().getId());
        assertEquals(new BigDecimal("150.00"), item.getUnitPrice());
        
    }

}
