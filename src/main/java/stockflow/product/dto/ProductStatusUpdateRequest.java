package stockflow.product.dto;

import jakarta.validation.constraints.NotNull;
import stockflow.product.ProductStatus;

public record ProductStatusUpdateRequest(
   
    @NotNull ProductStatus status

){
}
