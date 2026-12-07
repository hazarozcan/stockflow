package stockflow;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record ProductCreateRequest (
    
    //Jakarta Bean Validation
    @NotBlank String productName,
    @NotBlank @Pattern (regexp = "[0-9]+") String barcodenumber,
    @Positive double costprice,
    @Positive double saleprice,
    @PositiveOrZero int stocklevel

){}
