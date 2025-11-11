package com.example.orders.jobs;

import com.example.orders.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PendingToProcessingJob {
    private static final Logger log = LoggerFactory.getLogger(PendingToProcessingJob.class);
    private final OrderService orderService;

    public PendingToProcessingJob(OrderService orderService) {
        this.orderService = orderService;
    }

    // Every 5 minutes
    @Scheduled(cron = "0 */5 * * * *")
    public void run() {
        int moved = orderService.autoAdvancePendingToProcessing();
        if (moved > 0) {
            log.info("Auto-advanced {} orders from PENDING to PROCESSING", moved);
        }
    }
}
