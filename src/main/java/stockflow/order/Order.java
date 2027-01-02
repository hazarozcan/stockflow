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
import stockflow.exception.EmptyOrderException;
import stockflow.exception.OrderItemNotFoundException;
import stockflow.exception.OrderNotModifiableException;
import stockflow.product.Product;

@Entity(name = "StockOrder")
@Table(name = "orders")
public class Order {

    @OneToMany(
            // Ilişkinin order değişkeni üzerinden yönetildiğini belirtir.(Java değişken
            // adı)
            mappedBy = "order",
            // Sipariş üzerinden gerçekleştirilen JPA işlemlerinin sipariş kalemlerine de
            // aktarılmasını sağlar.
            cascade = CascadeType.ALL,
            // Yönetilen bir siparişin listesinden çıkarılan kalemin veritabanından da
            // silinmesini sağlar.
            orphanRemoval = true)

    private List<OrderItem> orderItems = new ArrayList<>();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "order_status", nullable = false, length = 20)
    private OrderStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Version
    private Long version;

    public Order() {

        this.status = OrderStatus.DRAFT;
        this.createdAt = Instant.now();

    }

    // Sepete ürün ekleme işlemi yapar.
    // Ürün mevcutsa miktar arttırır () -> yeni ürün ile sipariş kalemi oluşturur.
    public void addItem(Product product, int quantity) {

        if (product == null || product.getId() == null || quantity <= 0) {
            throw new IllegalArgumentException("You must enter a valid value");
        }

        ensureDraft();

        for (OrderItem orderItem : orderItems) {

            if (orderItem.getProduct().getId().equals(product.getId())) {

                if (quantity > Integer.MAX_VALUE - orderItem.getQuantity()) {
                    throw new IllegalArgumentException("Order item quantity exceeds the maximum limit");
                }
                orderItem.changeQuantity(orderItem.getQuantity() + quantity);
                return;
            }
        }
        OrderItem orderItem = new OrderItem(this, product, quantity);
        orderItems.add(orderItem);
    }

    public void removeItem(Long itemId) {

        ensureDraft();
        if (itemId == null) {
            throw new IllegalArgumentException("Enter a valid value");
        }

        // **
        boolean hasRemoved = orderItems.removeIf(orderItem -> itemId.equals(orderItem.getId()));

        if (!(hasRemoved)) {
            throw new OrderItemNotFoundException(itemId);
        }

    }

    public void updateItemQuantity(Long itemId, int newQuantity) {

        ensureDraft();

        if (itemId == null) {
            throw new IllegalArgumentException("id cannot be NULL");

        }

        for (OrderItem orderItem : orderItems) {

            if (itemId.equals(orderItem.getId())) {

                orderItem.changeQuantity(newQuantity);
                return;

            }
        }
        throw new OrderItemNotFoundException(itemId);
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

    private void ensureDraft() {

        if (this.getStatus() != OrderStatus.DRAFT) {
            throw new OrderNotModifiableException(this.getStatus());
        }

    }

    void confirm(){
       
        ensureDraft();
       
        if (orderItems.isEmpty()) {
             
            throw new EmptyOrderException(); 
        }
        this.status = OrderStatus.CONFIRMED;

    }
}
