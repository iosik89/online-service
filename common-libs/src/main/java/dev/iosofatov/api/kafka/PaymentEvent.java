package dev.iosofatov.api.kafka;

import dev.iosofatov.api.http.OrderStatus;
import lombok.Builder;
import java.math.BigDecimal;

@Builder
public record PaymentEvent(
        Long orderId,
        OrderStatus status,
        Long paymentId,
        BigDecimal amount
) {
}
