package com.platinumcoin.observability.infrastructure.rest;

import com.platinumcoin.observability.application.domain.Order;
import com.platinumcoin.observability.application.usecase.FindOrderUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/orders")
@Validated
@RequiredArgsConstructor
public class OrderController {

    private final FindOrderUseCase findOrderUseCase;

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable UUID id) {
        log.info("Buscando pedido com ID: {}", id);
        Order order = findOrderUseCase.execute(id);
        return ResponseEntity.ok(order);
    }

}