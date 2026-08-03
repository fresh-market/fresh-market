package com.example.freshmarket.modules.order.scheduler;

import com.example.freshmarket.modules.order.service.CancelExpiredOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderAutoCancelScheduler {

    private final CancelExpiredOrderService orderService;

    @Scheduled(cron = "0 0/10 * * * *")
    public void cancelExpiredOrders() {
        orderService.cancelExpiredOrders();
    }

}
