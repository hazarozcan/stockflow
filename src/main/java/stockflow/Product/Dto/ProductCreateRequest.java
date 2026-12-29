package stockflow.Product.Dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record ProductCreateRequest (
    
    //Jakarta Bean Validation
    @NotBlank String productName,
    @NotBlank @Pattern (regexp = "[0-9]+") String barcodenumber,
    @Positive @NotNull @Digits(integer = 10, fraction = 2) BigDecimal costprice,
    @Positive @NotNull @Digits(integer = 10, fraction = 2) BigDecimal saleprice,
    @PositiveOrZero int stocklevel

){}
