package com.example.orders.api.dto;

import com.example.orders.domain.OrderStatus;
import java.time.OffsetDateTime;
import java.util.List;

public class OrderResponse {
    public Long id;
    public Long customerId;
    public OrderStatus status;
    public Long totalAmountCents;
    public String currency;
    public OffsetDateTime createdAt;
    public OffsetDateTime updatedAt;
    public OffsetDateTime canceledAt;
    public String idempotencyKey;
    public List<OrderItemResponse> items;

    public static class OrderItemResponse {
        public Long id;
        public Long productId;
        public String sku;
        public Long unitPriceCents;
        public Integer quantity;
        public Long lineTotalCents;
    }
}
