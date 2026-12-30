
package com.rahul.gatewayserver.filters;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Slf4j
@Order(1)
@Component
public class RequestLoggingFilter implements GlobalFilter {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        long startTime = System.nanoTime();

        String method = exchange.getRequest().getMethod().name();
        String uri = exchange.getRequest().getURI().toString();

        log.info("Routing request {} {}", method, uri);

        return chain.filter(exchange)
                .doFinally(signalType -> {

                    long duration = Duration
                            .ofNanos(System.nanoTime() - startTime)
                            .toMillis();

                    HttpStatusCode status = exchange.getResponse().getStatusCode();

                    log.info(
                            "Completed request {} {} with status {} in {} ms (signal: {})",
                            method,
                            uri,
                            status,
                            duration,
                            signalType);
                });

    }

}
