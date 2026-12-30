
package com.rahul.accounts.controller;

import com.rahul.accounts.dto.AccountsContactInfoDto;
import com.rahul.accounts.dto.ErrorResponseDto;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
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

    private final Environment environment;

    private final AccountsContactInfoDto accountsContactInfoDto;

    @Value("${build.version}")
    private String buildVersion;

    public BasicInfoController(Environment environment, AccountsContactInfoDto accountsContactInfoDto) {

        this.environment = environment;
        this.accountsContactInfoDto = accountsContactInfoDto;

    }

    @Operation(
            summary = "Get Build Information",
            description = "Get Build Information that is deployed into accounts microservices"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "HTTP Status OK"),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))
            )
    })
    @Retry(name = "getBuildInfo", fallbackMethod = "getBuildInfoFallback")
    @GetMapping("/build-info")
    public ResponseEntity<String> getBuildInfo() {

        log.debug("Received request to retrieve Accounts Microservice build information.");

        log.info(
                "Build information retrieved successfully. operation={}, buildVersion={}",
                "GET_BUILD_INFO",
                buildVersion
        );

        return ResponseEntity.ok(buildVersion);

    }

    public ResponseEntity<String> getBuildInfoFallback(Throwable throwable) {

        log.warn(
                "Build information fallback triggered. operation={}, fallbackVersion={}, exceptionType={}",
                "GET_BUILD_INFO",
                "0.9",
                throwable.getClass().getSimpleName(),
                throwable
        );

        return ResponseEntity.ok("0.9");

    }

    @Operation(
            summary = "Get JAVA Version",
            description = "Get JAVA Version that is deployed into accounts microservices"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "HTTP Status OK"),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))
            )
    })
    @RateLimiter(name = "getJavaVersion", fallbackMethod = "getJavaVersionFallback")
    @GetMapping("/java-version")
    public ResponseEntity<String> getJavaVersion() {

        log.debug("Received request to retrieve Java runtime information.");

        String javaHome = environment.getProperty("JAVA_HOME");

        log.info(
                "Java runtime information retrieved. operation={}, javaHomeConfigured={}",
                "GET_JAVA_VERSION",
                javaHome != null
        );

        return ResponseEntity.ok(javaHome);

    }

    public ResponseEntity<String> getJavaVersionFallback(Throwable throwable) {

        log.warn(
                "Java version rate limiter fallback triggered. operation={}, exceptionType={}",
                "GET_JAVA_VERSION",
                throwable.getClass().getSimpleName()
        );

        return ResponseEntity.ok("Java 25");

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
    })
    @GetMapping("/contact-info")
    public ResponseEntity<AccountsContactInfoDto> getContactInfo() {

        log.debug("Received request to retrieve Accounts Microservice contact information.");

        log.info(
                "Contact information retrieved successfully. operation={}",
                "GET_CONTACT_INFO"
        );

        return ResponseEntity.ok(accountsContactInfoDto);

    }

}
