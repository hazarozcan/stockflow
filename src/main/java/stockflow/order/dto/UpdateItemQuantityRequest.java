package stockflow.order.dto;

import jakarta.validation.constraints.Positive;

public record UpdateItemQuantityRequest(
        
    @Positive int quantity

) {}
