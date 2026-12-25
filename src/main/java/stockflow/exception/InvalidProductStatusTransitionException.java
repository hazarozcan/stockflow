package stockflow.exception;

import stockflow.ProductStatus;

public class InvalidProductStatusTransitionException extends RuntimeException {

    public InvalidProductStatusTransitionException(ProductStatus status) {
        super("Cannot change product status from DISCONTINUED to " + status);
    }
    
    
}
