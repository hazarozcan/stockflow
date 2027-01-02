package stockflow.exception;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.validation.FieldError;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ProductNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleProductNotFound(ProductNotFoundException exception) {

        return exception.getMessage();
    }

    @ExceptionHandler(DuplicateProductException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleDuplicateProduct(DuplicateProductException exception) {

        return exception.getMessage();
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleValidationErrors(MethodArgumentNotValidException exception) {

        Map<String, String> errors = new HashMap<>();

        for (FieldError ex : exception.getBindingResult().getFieldErrors()) {

            errors.put(ex.getField(), ex.getDefaultMessage());
        }

        return errors;
    }

    @ExceptionHandler(InsufficientStockException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleInsufficientStock(InsufficientStockException exception) {

        return exception.getMessage();
    }

    @ExceptionHandler(InvalidProductStatusTransitionException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleInvalidProductStatusTransition(InvalidProductStatusTransitionException exception) {
        return exception.getMessage();

    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleOptimisticLockingFailure(OptimisticLockingFailureException exception) {

        return "Product was modified by another operation. Please refresh and try again";

    }

    @ExceptionHandler(StockLimitExceededException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleStockLimitExceeded(StockLimitExceededException exception) {
        return exception.getMessage();
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ResponseEntity<String> handleDataIntegrityViolationException(DataIntegrityViolationException exception) {

        Throwable cause = exception.getMostSpecificCause();

        if (cause instanceof SQLException sqlException
                && "23505".equals((sqlException.getSQLState()))) {

            return ResponseEntity.status(HttpStatus.CONFLICT).body("A record with this unique value already exists.");
        }

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("A database error occurred.");
    }
    
    @ExceptionHandler(OrderNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleOrderNotFoundException(OrderNotFoundException exception){

        return exception.getMessage();
    }
    
    @ExceptionHandler(OrderItemNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleOrderItemNotFoundException(OrderItemNotFoundException exception){

        return exception.getMessage();
    }
  
    @ExceptionHandler(OrderNotModifiableException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleOrderNotModifiableException(OrderNotModifiableException exception){
     
        return exception.getMessage();
    }

    @ExceptionHandler(EmptyOrderException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleEmptyOrderException(EmptyOrderException exception){
     
        return exception.getMessage();
    }

    @ExceptionHandler(ProductNotAvailableException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleProductNotAvailableException(ProductNotAvailableException exception){
     
        return exception.getMessage();
    }

}
