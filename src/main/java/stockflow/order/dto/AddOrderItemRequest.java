package stockflow.order.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record AddOrderItemRequest(

        @NotBlank @Pattern(regexp = "[0-9] +")
        String barcode,
        
        @Positive int quantity

) {
}
