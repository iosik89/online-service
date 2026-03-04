package dev.iosofatov.order.service;

import dev.iosofatov.api.http.CreateOrderRequestDto;
import dev.iosofatov.api.http.OrderStatus;
import dev.iosofatov.api.kafka.OrderPaidEvent;
import dev.iosofatov.order.api.OrderEntityMapper;
import dev.iosofatov.order.domain.OrderEntity;
import dev.iosofatov.order.domain.OrderItemEntity;
import dev.iosofatov.order.domain.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository repository;
    private final OrderEntityMapper orderEntityMapper;
    private final KafkaTemplate<Long,OrderPaidEvent> kafkaTemplate;

    public OrderEntity create(CreateOrderRequestDto orderEntity){
        var entity = orderEntityMapper.toEntity(orderEntity);
        calculatePricingForOrder(entity);
        entity.setOrderStatus(OrderStatus.PENDING_PAYMENT);

        var saved = repository.save(entity);

        sendOrderPaidEvent(saved);

        return saved;
    }

    public OrderEntity getOrderOrThrow(Long id) {
        var orderItemEntityOptional = repository.findById(id);
        return orderItemEntityOptional
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Entity with id `%s` not found".formatted(id)));
    }

    private void calculatePricingForOrder(OrderEntity entity) {
        BigDecimal totalPrice = BigDecimal.ZERO;
        for (OrderItemEntity item : entity.getItems()) {
            var randomPrice = ThreadLocalRandom.current().nextDouble(100, 5000);
            item.setPriceAtPurchase(BigDecimal.valueOf(randomPrice));

            totalPrice = item.getPriceAtPurchase()
                    .multiply(BigDecimal.valueOf(item.getQuantity()))
                    .add(totalPrice);
        }
        entity.setTotalAmount(totalPrice);
    }

    private void sendOrderPaidEvent(OrderEntity entity){
        kafkaTemplate.send(
                "new_orders",
                entity.getId(),
                OrderPaidEvent.builder()
                        .orderId(entity.getId())
                        .amount(entity.getTotalAmount())
                        .paymentId(entity.getId())
                        .build()
                ).thenAccept(result -> log.info("Order Paid event sent: id={}", entity.getId()));
    }

}
