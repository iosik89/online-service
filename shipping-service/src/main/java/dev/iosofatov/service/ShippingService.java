package dev.iosofatov.service;

import dev.iosofatov.api.http.OrderStatus;
import dev.iosofatov.api.kafka.DeliveryAssignedEvent;
import dev.iosofatov.api.kafka.PaymentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Random;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShippingService {

    private final KafkaTemplate<Long, DeliveryAssignedEvent> kafkaTemplate;

    public void processDeliivery(PaymentEvent event) {
        // здесь симуляция отправки
        DeliveryAssignedEvent shippingEvent =
                DeliveryAssignedEvent.builder()
                                .orderId(event.orderId())
                                .courierName(UUID.randomUUID().toString().substring(0, 8))
                                .status(OrderStatus.DELIVERED)
                                .build();

            Objects.requireNonNull(shippingEvent.orderId(), "orderId must not be null");

            kafkaTemplate.send("sent_orders", event.orderId(), shippingEvent)
                    .thenAccept(result -> log.info("Order shipping event sent: id={}", event.paymentId()));


    }


}
