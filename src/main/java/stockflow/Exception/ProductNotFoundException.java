package stockflow.Exception;

public class ProductNotFoundException extends RuntimeException{
   
    public ProductNotFoundException(String barcode){
        super("Product not found: " + barcode);

    }
    
}
