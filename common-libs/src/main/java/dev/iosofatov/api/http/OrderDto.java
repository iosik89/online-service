package dev.iosofatov.api.http;

import java.math.BigDecimal;
import java.util.Set;


public record OrderDto(
        Long id,
        Long customerId,
        String address,
        BigDecimal totalAmount,
        String courierName,
        OrderStatus orderStatus,
        Set<OrderItemDto> items
) {
}
