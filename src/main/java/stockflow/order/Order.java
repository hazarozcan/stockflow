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


    
    

    
}
