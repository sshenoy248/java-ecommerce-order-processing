package com.example.orders.api;

import com.example.orders.api.dto.CreateOrderRequest;
import com.example.orders.api.dto.OrderResponse;
import com.example.orders.api.dto.UpdateStatusRequest;
import com.example.orders.domain.Order;
import com.example.orders.domain.OrderStatus;
import com.example.orders.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest req,
                                                @RequestHeader(name = "Idempotency-Key", required = false) String idemKey) {
        Order created = orderService.createOrder(req, idemKey);
        return ResponseEntity.status(HttpStatus.CREATED).body(OrderMapper.toResponse(created));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> get(@PathVariable Long id) {
        return orderService.getOrder(id)
                .map(o -> ResponseEntity.ok(OrderMapper.toResponse(o)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> list(@RequestParam(name = "status", required = false) OrderStatus status) {
        List<OrderResponse> resp = orderService.listOrders(status).stream()
                .map(OrderMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(resp);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateStatusRequest body) {
        try {
            Order updated = orderService.updateStatus(id, body.toStatus);
            return ResponseEntity.ok(OrderMapper.toResponse(updated));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(409).body(
                java.util.Map.of("error", "INVALID_TRANSITION", "message", ex.getMessage())
            );
        }
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<?> cancel(@PathVariable Long id) {
        try {
            Order canceled = orderService.cancel(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(409).body(
                java.util.Map.of("error", "CANNOT_CANCEL_NON_PENDING", "message", ex.getMessage())
            );
        } catch (java.util.NoSuchElementException ex) {
            return ResponseEntity.notFound().build();
        }
    }
}
