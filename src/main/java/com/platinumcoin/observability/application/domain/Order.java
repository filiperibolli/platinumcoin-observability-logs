package com.platinumcoin.observability.application.domain;


import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Order {

    private UUID id;

    private BigDecimal total;

    public static Order createOrder(UUID id, BigDecimal total) {
        Order o = Order.builder()
                .id(id)
                .total(total)
                .build();
        return o;
    }
}