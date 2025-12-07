package com.ecom.cart_service.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class AddToCartDTO {
    @NotNull(message = "{user.id.notnull}")
    @Positive(message = "{user.id.positive}")
    private Long userId;

    @NotNull(message = "{product.id.notnull}")
    @Positive(message = "{product.id.positive}")
    private Long productId;

    @NotNull(message = "{product.name.notnull}")
    @Size(min = 1, max = 255, message = "{product.name.min-and-max}")
    private String productName;

    @NotNull(message = "{price.notnull}")
    @Positive(message = "{price.positive}")
    @Digits(integer = 8, fraction = 2, message = "{price.max-length}")
    private BigDecimal price;

    @NotNull(message = "{quantity.notnull}")
    @Positive(message = "{quantity.positive}")
    @Min(value = 1, message = "{quantity.min}")
    @Max(value = 9999, message = "{quantity.max}")
    private Integer quantity;
}
