package dev.iosofatov.service;

import dev.iosofatov.api.http.OrderStatus;
import dev.iosofatov.api.kafka.OrderPaidEvent;
import dev.iosofatov.api.kafka.PaymentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Random;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final KafkaTemplate<Long, PaymentEvent> kafkaTemplate;

    public void processPayment(OrderPaidEvent orderPaidEvent){
        // здесь симуляция оплаты
        boolean success = new Random().nextBoolean();
        PaymentEvent paymentEvent = PaymentEvent.builder()
                .orderId(orderPaidEvent.orderId())
                .paymentId(orderPaidEvent.paymentId())
                .amount(orderPaidEvent.amount())
                .status(success ? OrderStatus.PAID : OrderStatus.PAYMENT_FAILED)
                .build();

        Objects.requireNonNull(paymentEvent.orderId(), "orderId must not be null");

        kafkaTemplate.send("payed_orders", orderPaidEvent.orderId(), paymentEvent)
                .thenAccept(result -> log.info("Order Paid paymentEvent sent: id={}", paymentEvent.paymentId()));

    }
}