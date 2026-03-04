package dev.iosofatov.api.http;

public record OrderItemRequestDto(
        Long itemId,
        Integer quantity,
        String name
) {}
