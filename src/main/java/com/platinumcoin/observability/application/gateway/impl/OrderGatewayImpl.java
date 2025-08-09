package com.platinumcoin.observability.application.gateway.impl;


import ch.qos.logback.core.testUtil.RandomUtil;
import com.platinumcoin.observability.application.domain.Order;
import com.platinumcoin.observability.application.gateway.OrderGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderGatewayImpl implements OrderGateway {

    @Override
    public Optional<Order> findById(UUID id) {
        String key = id.toString();
        return Optional.ofNullable(Order.createOrder(UUID.randomUUID(), new BigDecimal(RandomUtil.getPositiveInt())));
    }
}