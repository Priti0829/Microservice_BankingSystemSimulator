package com.example.banking.gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
public class CorrelationFilter implements GlobalFilter, Ordered {

    public static final String HEADER = "X-Correlation-Id";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String corr = exchange.getRequest().getHeaders().getFirst(HEADER);
        if (corr == null || corr.isBlank()) {
            corr = UUID.randomUUID().toString();
        }
        ServerWebExchange mutated = exchange.mutate()
                .request(exchange.getRequest().mutate().header(HEADER, corr).build())
                .build();
        return chain.filter(mutated);
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
