package com.ecom.cart_service.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Builder
public class UpdateQuantityDTO {
    @NotNull(message = "{quantity.notnull}")
    @Min(value = 1, message = "{quantity.min}")
    private Integer quantity;
}
