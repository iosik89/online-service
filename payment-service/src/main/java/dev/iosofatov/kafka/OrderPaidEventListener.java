package dev.iosofatov.kafka;

import dev.iosofatov.api.kafka.OrderPaidEvent;
import dev.iosofatov.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderPaidEventListener {

    private final PaymentService paymentService;

    @KafkaListener(topics = "new_orders", groupId = "payment-service-group", containerFactory = "paymentListenerContainerFactory")
    public void handle(OrderPaidEvent event){
        log.info("Received new order event: {}", event.orderId());
        paymentService.processPayment(event);
    }
}
