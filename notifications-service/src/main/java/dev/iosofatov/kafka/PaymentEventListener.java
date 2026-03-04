package dev.iosofatov.kafka;

import dev.iosofatov.api.kafka.DeliveryAssignedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventListener {

    @KafkaListener(topics = "sent_orders", groupId = "notifications-service-group")
    public void handleNotification(DeliveryAssignedEvent event) {

        log.info("УВЕДОМЛЕНИЕ ПОЛЬЗОВАТЕЛЮ: Ваш заказ №{} успешно отгружен! Курьер: {}",
                event.orderId(),
                event.courierName());

    }
}
