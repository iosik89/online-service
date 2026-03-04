package dev.iosofatov.kafka;

import dev.iosofatov.api.kafka.PaymentEvent;
import dev.iosofatov.service.ShippingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventListener {

    private final ShippingService paymentService;

    @KafkaListener(topics = "payed_orders", groupId = "shipping-service-group", containerFactory = "deliveryListenerContainerFactory")
    public void handle(PaymentEvent event){
        log.info("Received new paid order event: {}", event.orderId());
        paymentService.processDeliivery(event);
    }
}
