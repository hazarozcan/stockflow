package stockflow.exception;

public class EmptyOrderException extends RuntimeException {

    public EmptyOrderException(){
        
        super("An empty order cannot be confirmed.");
        
    }
    
}

