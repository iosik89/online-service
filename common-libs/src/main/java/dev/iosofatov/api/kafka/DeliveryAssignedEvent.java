package dev.iosofatov.api.kafka;

import dev.iosofatov.api.http.OrderStatus;
import lombok.Builder;

@Builder
public record DeliveryAssignedEvent(
        Long orderId,
        String courierName,
        OrderStatus status
) {}

