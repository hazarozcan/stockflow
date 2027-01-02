package stockflow.exception;

public class ProductNotAvailableException extends RuntimeException {

    public ProductNotAvailableException(){
        
        super("applicable products must be in an ACTIVE state");
        
    }
    
}
