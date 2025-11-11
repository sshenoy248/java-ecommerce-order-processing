package com.example.orders.api;

import com.example.orders.api.dto.OrderResponse;
import com.example.orders.domain.Order;
import com.example.orders.domain.OrderItem;

import java.util.stream.Collectors;

public class OrderMapper {
    public static OrderResponse toResponse(Order o) {
        OrderResponse r = new OrderResponse();
        r.id = o.getId();
        r.customerId = o.getCustomerId();
        r.status = o.getStatus();
        r.totalAmountCents = o.getTotalAmountCents();
        r.currency = o.getCurrency();
        r.createdAt = o.getCreatedAt();
        r.updatedAt = o.getUpdatedAt();
        r.canceledAt = o.getCanceledAt();
        r.idempotencyKey = o.getIdempotencyKey();
        r.items = o.getItems().stream().map(OrderMapper::toItem).collect(Collectors.toList());
        return r;
    }

    private static OrderResponse.OrderItemResponse toItem(OrderItem it) {
        OrderResponse.OrderItemResponse ir = new OrderResponse.OrderItemResponse();
        ir.id = it.getId();
        ir.productId = it.getProductId();
        ir.sku = it.getSku();
        ir.unitPriceCents = it.getUnitPriceCents();
        ir.quantity = it.getQuantity();
        ir.lineTotalCents = it.getLineTotalCents();
        return ir;
    }
}
