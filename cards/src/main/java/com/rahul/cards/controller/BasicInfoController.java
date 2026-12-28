package com.rahul.cards.controller;

import com.rahul.cards.dto.CardsContactInfoDto;
import com.rahul.cards.dto.ErrorResponseDto;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/config-info")
@Slf4j
public class BasicInfoController {

    private final Environment environment;  // Read the Configuration using environment interface

    private final CardsContactInfoDto cardsContactInfoDto;

    @Value("${build.version}")
    private String buildVersion;

    public BasicInfoController(Environment environment, CardsContactInfoDto cardsContactInfoDto) {
        this.environment = environment;
        this.cardsContactInfoDto = cardsContactInfoDto;
    }

    @Operation(
            summary = "Get Build Information",
            description = "Get Build Information that is deployed into cards microservices"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "HTTP Status OK"),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))
            )
    })
    @Bulkhead(name = "getBuildInfo", fallbackMethod = "getBuildInfoFallback")
    @GetMapping("/build-info")
    public ResponseEntity<String> getBuildInfo() throws InterruptedException {

        log.debug("getBuildInfo() method Invoked");

        Thread.sleep(6000);

        return ResponseEntity.ok(buildVersion);

    }

    public ResponseEntity<String> getBuildInfoFallback(Throwable throwable) {

        log.debug("getBuildInfoFallback() method Invoked");

        return ResponseEntity.ok("GetBuildInfo API Fallback - Too many concurrent requests, please try again later!!!");

    }

    @Operation(
            summary = "Get JAVA Version",
            description = "Get JAVA Version that is deployed into cards microservices"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "HTTP Status OK"),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))
            )
    })
    @GetMapping("/java-version")
    public ResponseEntity<String> getJavaVersion() {

        return ResponseEntity.ok(environment.getProperty("JAVA_HOME"));

    }

    @Operation(
            summary = "Get Contact Info",
            description = "Contact Info details that can be reached out in case of any issues"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "HTTP Status OK"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponseDto.class)
                    )
            )
    }
    )
    @GetMapping("/contact-info")
    public ResponseEntity<CardsContactInfoDto> getContactInfo() {

        return ResponseEntity.ok(cardsContactInfoDto);

    }

}
