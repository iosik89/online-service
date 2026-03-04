package dev.iosofatov.order.kafka;

import dev.iosofatov.api.kafka.DeliveryAssignedEvent;
import dev.iosofatov.api.kafka.PaymentEvent;
import dev.iosofatov.order.domain.OrderRepository;
import dev.iosofatov.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class StatusEventListener {

    private final OrderService orderService;
    private final OrderRepository repository;

    @KafkaListener(topics = "payed_orders",groupId = "order-service-group",containerFactory = "commonListenerFactory")
    public void handlePayment(PaymentEvent event) {
        var order = orderService.getOrderOrThrow(event.orderId());

        repository.save(order);
        log.info("Status {} order {}", order.getId(), order.getOrderStatus());
    }

    @KafkaListener(topics = "sent_orders", groupId = "order-service-group", containerFactory = "commonListenerFactory")
    public void handleShipping(DeliveryAssignedEvent shippingEvent) {
        var order = orderService.getOrderOrThrow(shippingEvent.orderId());
        order.setOrderStatus(shippingEvent.status());
        repository.save(order);
        log.info("Обновление статуса: Заказ {} отгружен", shippingEvent.orderId());
    }

}