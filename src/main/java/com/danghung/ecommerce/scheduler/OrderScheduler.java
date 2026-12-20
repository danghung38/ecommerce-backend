package com.danghung.ecommerce.scheduler;

import com.danghung.ecommerce.repository.OrderRepository;
import com.danghung.ecommerce.service.itf.OrderService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class OrderScheduler {
    OrderRepository orderRepository;
    OrderService orderService;

    @Scheduled(fixedDelay = 60_000, initialDelay = 60_000)
    public void cancelExpiredPayments() {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(16);
        for (String id : orderRepository.findExpiredPaymentIds(cutoff, PageRequest.of(0, 100))) {
            try {
                orderService.cancelExpiredPayment(id, cutoff);
            } catch (Exception ex) {
                log.error("Could not cancel unpaid order {}", id, ex);
            }
        }
    }
}
