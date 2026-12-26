
package com.rahul.gatewayserver.filters;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class ResponseTraceFilter {

    private final FilterUtility filterUtility;

    @Bean
    @Order(2)
    public GlobalFilter postGlobalFilter() {

        return (exchange, chain) -> {

            filterUtility.getCorrelationId(exchange.getRequest().getHeaders())
                    .ifPresent(correlationId -> {

                        exchange.getResponse().getHeaders()
                                .set(FilterUtility.CORRELATION_ID, correlationId);

                        log.debug("Adding correlation ID to outbound response headers: {}", correlationId);

                    });

            return chain.filter(exchange);

        };

    }

}
