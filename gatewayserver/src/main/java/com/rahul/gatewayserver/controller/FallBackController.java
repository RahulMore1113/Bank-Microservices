package com.rahul.gatewayserver.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@Slf4j
public class FallBackController {

    public Mono<String> contactSupport() {

        log.warn("Circuit breaker fallback triggered, routing request to contactSupport");

        return Mono.just("An error occurred. Please try after some time or contact support team!!!");

    }

}
