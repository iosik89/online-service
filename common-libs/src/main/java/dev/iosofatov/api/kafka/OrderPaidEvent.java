package dev.iosofatov.api.kafka;

import lombok.Builder;
import java.math.BigDecimal;

@Builder
public record OrderPaidEvent(
        Long orderId,
        Long paymentId,
        BigDecimal amount

) {
}
