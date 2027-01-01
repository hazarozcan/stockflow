package stockflow.exception;

public class OrderItemNotFoundException extends RuntimeException {

    public OrderItemNotFoundException(Long id) {
        super("Product not found with ID: " + id);
    }
    
    
}
