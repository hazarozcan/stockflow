package stockflow.product.dto;

import jakarta.validation.constraints.Positive;

public record StockUpdateRequest(
    
    @Positive int amount

){}
   
    
