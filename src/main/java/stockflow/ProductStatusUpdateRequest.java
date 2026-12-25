package stockflow;

import jakarta.validation.constraints.NotNull;

public record ProductStatusUpdateRequest(
   
    @NotNull ProductStatus status

){
}
