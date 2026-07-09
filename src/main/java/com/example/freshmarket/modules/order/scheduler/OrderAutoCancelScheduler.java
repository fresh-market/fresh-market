package com.example.freshmarket.modules.order.scheduler;

import com.example.freshmarket.modules.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderAutoCancelScheduler {

    private final OrderService orderService;

    @Scheduled(cron = "0 0/10 * * * *")
    public void cancelExpiredOrders() {
        // orderService에서 만료건 목록 받아와서 건별로 호출
    }

}
