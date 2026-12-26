
package com.rahul.gatewayserver.filters;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@Order(1)
@Component
@RequiredArgsConstructor
public class RequestTraceFilter implements GlobalFilter {

    private final FilterUtility filterUtility;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        String correlationId = filterUtility
                .getCorrelationId(exchange.getRequest().getHeaders())
                .orElseGet(() -> UUID.randomUUID().toString());

        ServerWebExchange updatedExchange =
                filterUtility.setCorrelationId(exchange, correlationId);

        log.debug("Processing request with correlation ID: {}", correlationId);

        return chain.filter(updatedExchange);

    }

}
