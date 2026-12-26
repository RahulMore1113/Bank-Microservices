
package com.rahul.gatewayserver.filters;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;

import java.util.Optional;

@Component
public class FilterUtility {

    public static final String CORRELATION_ID = "eazybank-correlation-id";

    public Optional<String> getCorrelationId(HttpHeaders requestHeaders) {

        return Optional.ofNullable(requestHeaders.get(CORRELATION_ID))
                .flatMap(headers -> headers.stream()
                        .filter(StringUtils::hasText)
                        .findFirst());

    }

    public ServerWebExchange setRequestHeader(ServerWebExchange exchange, String name, String value) {

        return exchange.mutate()
                .request(request -> request
                        .headers(headers -> headers.set(name, value)))
                .build();

    }

    public ServerWebExchange setCorrelationId(ServerWebExchange exchange, String correlationId) {

        return setRequestHeader(exchange, CORRELATION_ID, correlationId);

    }

}
