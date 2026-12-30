package stockflow.exception;

public class OrderNotFoundException extends RuntimeException{

    public OrderNotFoundException(Long id) {
        super("Order number "+ id +" could not be found");
    }
    
}
