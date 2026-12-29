package stockflow.Product.exception;

public class StockLimitExceededException extends RuntimeException {

    public StockLimitExceededException(int stocklevel,int amount) {
        super("Insufficient stock: current stock level is " + stocklevel + ", but requested amount is " + amount);
    }

    
    
}
