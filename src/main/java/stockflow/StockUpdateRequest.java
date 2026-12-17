package stockflow;

import jakarta.validation.constraints.Positive;

public record StockUpdateRequest(
    
    @Positive int amount

){}
   
    
