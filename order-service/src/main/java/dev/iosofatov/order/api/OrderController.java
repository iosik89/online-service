package dev.iosofatov.order.api;

import dev.iosofatov.api.http.CreateOrderRequestDto;
import dev.iosofatov.api.http.OrderDto;
import dev.iosofatov.order.service.OrderService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/orders")
@AllArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final OrderEntityMapper orderEntityMapper;

    @PostMapping
    public OrderDto create(@RequestBody CreateOrderRequestDto request){
        log.info("Create order ={}",request);
        var saved = orderService.create(request);
        return orderEntityMapper.toOrderDto(saved);
    }

    @GetMapping("/{id}")
    public OrderDto getOrder(@PathVariable Long id) {
        log.info("Retrieving order with id {}", id);
        var found = orderService.getOrderOrThrow(id);
        return orderEntityMapper.toOrderDto(found);
    }


}
