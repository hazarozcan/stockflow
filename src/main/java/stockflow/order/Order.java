package stockflow.order;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;


import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import stockflow.product.Product;

@Entity(name = "StockOrder")
@Table(name = "orders")
public class Order {

    @OneToMany (
        //Ilişkinin order değişkeni üzerinden yönetildiğini belirtir.(Java değişken adı)
        mappedBy = "order",
        //Sipariş üzerinden gerçekleştirilen JPA işlemlerinin sipariş kalemlerine de aktarılmasını sağlar.
        cascade = CascadeType.ALL,
        //Yönetilen bir siparişin listesinden çıkarılan kalemin veritabanından da silinmesini sağlar.
        orphanRemoval = true
    )
    
    private List<OrderItem> orderItems = new ArrayList<>();
   
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated (EnumType.STRING)
    @Column (name = "order_status", nullable = false, length = 20)   
    private OrderStatus status;

    @Column (name = "created_at", nullable = false , updatable = false)
    private Instant createdAt;
    
    @Version
    private Long version;

    public Order() {
        
        this.status = OrderStatus.DRAFT;
        this.createdAt = Instant.now();

    }

    public void addItem(Product product,int quantity){
        
        if (status != OrderStatus.DRAFT) {
            throw new IllegalStateException("Only draft orders can be modified");
        }

        OrderItem orderItem = new OrderItem(this, product, quantity);
        orderItems.add(orderItem); 

    }
    public void updateItemQuantity(Long itemId, int newQuantity){
       
        if (status != OrderStatus.DRAFT) {
            throw new IllegalArgumentException("Order not available");
        }

        for (OrderItem orderItem : orderItems) {
           
            if (orderItem.getId() == itemId) {
                
                orderItem.changeQuantity(newQuantity);
                
            }
            
        }
    }

    public List<OrderItem> getOrderItems() {
        return List.copyOf(orderItems);
    }

    public Long getId() {
        return id;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    
    

    
}
