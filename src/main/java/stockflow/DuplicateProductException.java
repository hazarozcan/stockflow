package stockflow;

public class DuplicateProductException extends RuntimeException {

    public DuplicateProductException(String barcode){
        
        super("Product already exists: "  + barcode);
        
    }
    
}
