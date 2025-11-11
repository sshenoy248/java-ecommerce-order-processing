package com.example.orders.api.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public class CreateOrderRequest {
    @NotNull
    public Long customerId;

    @NotBlank
    @Size(min=3, max=3)
    public String currency = "USD";

    @NotEmpty
    public List<Item> items;

    public String idempotencyKey;

    public static class Item {
        @NotNull public Long productId;
        @NotBlank public String sku;
        @NotNull @PositiveOrZero public Long unitPriceCents;
        @NotNull @Positive public Integer quantity;
    }
}
