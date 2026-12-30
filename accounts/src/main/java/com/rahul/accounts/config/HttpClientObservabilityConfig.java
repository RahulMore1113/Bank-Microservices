
package com.rahul.accounts.config;

import io.micrometer.context.ContextExecutorService;
import io.micrometer.context.ContextSnapshotFactory;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.boot.restclient.RestClientCustomizer;
import org.springframework.boot.restclient.observation.ObservationRestClientCustomizer;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JCircuitBreakerFactory;
import org.springframework.cloud.client.circuitbreaker.Customizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.observation.DefaultClientRequestObservationConvention;

import java.util.concurrent.Executors;

@Configuration
public class HttpClientObservabilityConfig {

    @Bean
    public RestClientCustomizer restClientObservationCustomizer(ObservationRegistry observationRegistry) {

        return new ObservationRestClientCustomizer(observationRegistry, new DefaultClientRequestObservationConvention());

    }

    @Bean
    public Customizer<Resilience4JCircuitBreakerFactory> contextPropagatingExecutorCustomizer() {

        ContextSnapshotFactory snapshotFactory = ContextSnapshotFactory.builder().build();

        return factory -> factory
                .configureExecutorService(ContextExecutorService.wrap(Executors.newCachedThreadPool(), snapshotFactory));

    }

}
