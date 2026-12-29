package stockflow.Product.Dto;

import jakarta.validation.constraints.NotNull;
import stockflow.Product.ProductStatus;

public record ProductStatusUpdateRequest(
   
    @NotNull ProductStatus status

){
}
