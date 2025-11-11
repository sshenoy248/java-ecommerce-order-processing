package com.example.orders.service;

import com.example.orders.api.dto.CreateOrderRequest;
import com.example.orders.domain.*;
import com.example.orders.repo.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {
    private final OrderRepository orderRepo;
    private final OrderItemRepository itemRepo;
    private final OrderStatusHistoryRepository historyRepo;

    public OrderService(OrderRepository orderRepo, OrderItemRepository itemRepo, OrderStatusHistoryRepository historyRepo) {
        this.orderRepo = orderRepo;
        this.itemRepo = itemRepo;
        this.historyRepo = historyRepo;
    }

    @Transactional
    public Order createOrder(CreateOrderRequest req, String idempotencyKeyHeader) {
        String key = (req.idempotencyKey != null) ? req.idempotencyKey : idempotencyKeyHeader;
        if (key != null && !key.isBlank()) {
            Optional<Order> existing = orderRepo.findByIdempotencyKey(key);
            if (existing.isPresent()) {
                return existing.get();
            }
        }

        Order order = new Order();
        order.setCustomerId(req.customerId);
        order.setCurrency(req.currency);
        order.setStatus(OrderStatus.PENDING);
        order.setIdempotencyKey(key);

        long total = 0;
        for (CreateOrderRequest.Item in : req.items) {
            OrderItem item = new OrderItem();
            item.setProductId(in.productId);
            item.setSku(in.sku);
            item.setUnitPriceCents(in.unitPriceCents);
            item.setQuantity(in.quantity);
            long line = in.unitPriceCents * in.quantity;
            item.setLineTotalCents(line);
            order.addItem(item);
            total += line;
        }
        order.setTotalAmountCents(total);

        Order saved = orderRepo.save(order);
        OrderStatusHistory h = new OrderStatusHistory();
        h.setOrder(saved);
        h.setFromStatus(null);
        h.setToStatus(OrderStatus.PENDING);
        h.setReason("created");
        historyRepo.save(h);

        return saved;
    }

    public Optional<Order> getOrder(Long id) {
        return orderRepo.findById(id);
    }

    public List<Order> listOrders(OrderStatus status) {
        if (status == null) return orderRepo.findAll();
        return orderRepo.findByStatus(status);
    }

    @Transactional
    public Order updateStatus(Long orderId, OrderStatus toStatus) {
        Order order = orderRepo.findWithLockingById(orderId).orElseThrow();
        OrderStatus from = order.getStatus();

        if (from == OrderStatus.PENDING && (toStatus == OrderStatus.PROCESSING || toStatus == OrderStatus.CANCELED)) {
            // ok
        } else if (from == OrderStatus.PROCESSING && toStatus == OrderStatus.SHIPPED) {
            // ok
        } else if (from == OrderStatus.SHIPPED && toStatus == OrderStatus.DELIVERED) {
            // ok
        } else {
            throw new IllegalStateException("INVALID_TRANSITION from " + from + " to " + toStatus);
        }

        order.setStatus(toStatus);
        if (toStatus == OrderStatus.CANCELED) {
            order.setCanceledAt(OffsetDateTime.now());
        }
        Order saved = orderRepo.save(order);

        OrderStatusHistory h = new OrderStatusHistory();
        h.setOrder(saved);
        h.setFromStatus(from);
        h.setToStatus(toStatus);
        h.setReason("manual/update");
        historyRepo.save(h);

        return saved;
    }

    @Transactional
    public Order cancel(Long orderId) {
        Order order = orderRepo.findWithLockingById(orderId).orElseThrow();
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException("CANNOT_CANCEL_NON_PENDING");
        }
        return updateStatus(orderId, OrderStatus.CANCELED);
    }

    @Transactional
    public int autoAdvancePendingToProcessing() {
        List<Order> all = orderRepo.findByStatus(OrderStatus.PENDING);
        int count = 0;
        for (Order o : all) {
            o.setStatus(OrderStatus.PROCESSING);
            orderRepo.save(o);

            OrderStatusHistory h = new OrderStatusHistory();
            h.setOrder(o);
            h.setFromStatus(OrderStatus.PENDING);
            h.setToStatus(OrderStatus.PROCESSING);
            h.setReason("auto-advance (5m job)");
            historyRepo.save(h);

            count++;
        }
        return count;
    }
}
