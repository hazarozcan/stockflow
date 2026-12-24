package stockflow;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record ProductUpdateRequest(

    @NotBlank String productName,
    @Positive double costprice,
    @Positive double saleprice
){}
    

