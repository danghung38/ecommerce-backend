package com.danghung.ecommerce.scheduler;

import com.danghung.ecommerce.entity.Order;
import com.danghung.ecommerce.entity.TrackingLog;
import com.danghung.ecommerce.enums.OrderStatus;
import com.danghung.ecommerce.repository.TrackingLogRepository;
import com.danghung.ecommerce.service.itf.EmailService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class NotificationScheduler {
    TrackingLogRepository trackingLogRepository;
    EmailService emailService;

    @Scheduled(fixedDelay = 5_000, initialDelay = 60_000)
    public void sendOrderStatusNotifications() {
        List<TrackingLog> logs = trackingLogRepository.findPendingNotifications(
                List.of(
                        OrderStatus.SHIPPING,
                        OrderStatus.DELIVERED,
                        OrderStatus.RETURNED,
                        OrderStatus.RETURN_REJECTED
                ),
                PageRequest.of(0, 100)
        );

        for (TrackingLog logItem : logs) {
            String logId = logItem.getId();
            Order order = logItem.getOrder();
            String email = order.getUser().getEmail();
            String name = order.getRecipientName();
            String trackingNumber = order.getTrackingNumber();

            String message = switch (logItem.getStatus()) {
                case SHIPPING -> "Đơn hàng của bạn (mã vận đơn: " + trackingNumber
                        + ") đang trên đường giao. Vui lòng để ý điện thoại để nhận hàng.";
                case DELIVERED -> "Đơn hàng của bạn (mã vận đơn: " + trackingNumber
                        + ") đã giao thành công. Cảm ơn bạn đã mua hàng tại TechStore!";
                case RETURNED -> "Quá trình hoàn trả đơn hàng của bạn đã hoàn tất.";
                case RETURN_REJECTED -> "Yêu cầu hoàn trả đơn hàng của bạn đã bị từ chối.";
                default -> null;
            };

            if (message == null) {
                continue;
            }

            emailService.sendOrderStatusEmail(email, name, message)
                        .thenAccept(sent -> {
                            if (Boolean.TRUE.equals(sent)) trackingLogRepository.markAsNotified(logId);
                        }).exceptionally(ex -> {
                            log.error("Failed to mark tracking log {} as notified", logId, ex);
                            return null;
                        });
        }
    }
}