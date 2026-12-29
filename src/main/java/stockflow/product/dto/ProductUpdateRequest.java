package stockflow.product.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ProductUpdateRequest(

    @NotBlank String productName,
    @Positive @NotNull @Digits(integer = 10, fraction = 2) BigDecimal costprice,
    @Positive @NotNull @Digits(integer = 10, fraction = 2) BigDecimal saleprice
){}
    

