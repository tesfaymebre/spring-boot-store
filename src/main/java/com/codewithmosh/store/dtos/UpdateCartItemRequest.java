package com.codewithmosh.store.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import lombok.Data;

@Data
public class UpdateCartItemRequest {

    @NotNull
    @Min(value = 1, message = "Quantity must be greater than 0")
    @Max(value = 1000, message = "Quantity must be less than 1000")
    private Integer quantity;
}
