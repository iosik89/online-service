package dev.iosofatov.api.http;

import java.math.BigDecimal;

public record OrderItemDto(
        Long id,
        Long itemId,
        Integer quantity,
        BigDecimal priceAtPurchase
) {

}
