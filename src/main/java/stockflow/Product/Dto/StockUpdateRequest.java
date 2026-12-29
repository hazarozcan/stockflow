package stockflow.Product.Dto;

import jakarta.validation.constraints.Positive;

public record StockUpdateRequest(
    
    @Positive int amount

){}
   
    
