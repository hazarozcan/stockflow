package stockflow.exception;

public class InsufficientaStockException extends RuntimeException {

    public InsufficientaStockException(int stocklevel, int amount) {
        super("Insufficient stock: current stock level is " + stocklevel + ", but requested amount is " + amount);
    }
    
    
}
