package md.impact.ecommerce.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMax;

public record ProductRequest(

    @NotBlank String name,
    String description,

    @NotNull @DecimalMin(value = "0.0", inclusive = true) BigDecimal price,
    @NotNull @Min(0) Integer stock,
    @NotNull Long categoryId,
    @DecimalMax(value = "100.0", inclusive = true) BigDecimal discountPercentage

){}