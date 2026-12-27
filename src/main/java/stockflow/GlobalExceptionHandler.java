package stockflow;

import java.util.HashMap;
import java.util.Map;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import stockflow.exception.*;

import org.springframework.validation.FieldError;

@RestControllerAdvice 
public class GlobalExceptionHandler {
   
    @ExceptionHandler (ProductNotFoundException.class)
    @ResponseStatus (HttpStatus.NOT_FOUND)
    public String handleProductNotFound(ProductNotFoundException exception){

        return exception.getMessage();
    }
    
    @ExceptionHandler (DuplicateProductException.class)
    @ResponseStatus (HttpStatus.CONFLICT)
    public String handleDuplicateProduct(DuplicateProductException exception){
        
        return exception.getMessage();
    }    


    @ExceptionHandler (MethodArgumentNotValidException.class)
    @ResponseStatus (HttpStatus.BAD_REQUEST)
    public Map<String,String> handleValidationErrors (MethodArgumentNotValidException exception){

        Map<String,String> errors = new HashMap<>();
        
        for (FieldError ex : exception.getBindingResult().getFieldErrors() ) {

            errors.put(ex.getField(), ex.getDefaultMessage());        
        }

        return errors;
    }

    @ExceptionHandler (InsufficientStockException.class)
    @ResponseStatus (HttpStatus.CONFLICT)
    public String handleInsufficientStock(InsufficientStockException exception){  
        
        return exception.getMessage();
    }  

    @ExceptionHandler(InvalidProductStatusTransitionException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleInvalidProductStatusTransitionException(InvalidProductStatusTransitionException exception){
        return exception.getMessage();

    }

    @ExceptionHandler (OptimisticLockingFailureException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String OptimisticLockingFailureException(OptimisticLockingFailureException exception){

        return exception.getMessage();

    }




    

}
