package stockflow.Product.exception;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(int stocklevel, int amount) {
        super("Insufficient stock: current stock level is " + stocklevel + ", but requested amount is " + amount);
    }
    
    
}
