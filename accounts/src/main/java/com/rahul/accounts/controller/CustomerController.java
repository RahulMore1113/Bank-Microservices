
package com.rahul.accounts.controller;

import com.rahul.accounts.dto.CustomerDetailsDto;
import com.rahul.accounts.dto.ErrorResponseDto;
import com.rahul.accounts.service.ICustomersService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(
        name = "REST API for Customers in EazyBank",
        description = "REST API to fetch customer details"
)
@RestController
@RequestMapping(path = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
@AllArgsConstructor
@Validated
@Slf4j
public class CustomerController {

    private final ICustomersService customersService;

    @Operation(
            summary = "Fetch Customer Details REST API",
            description = "REST API to fetch customer details based on a mobile number"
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
    @GetMapping("/fetchCustomerDetails")
    public ResponseEntity<CustomerDetailsDto> fetchCustomerDetails(@RequestParam
                                                                   @Pattern(
                                                                           regexp = "[0-9]{10}",
                                                                           message = "Mobile number must be 10 digits"
                                                                   )
                                                                   String mobileNumber) {

        long startTime = System.nanoTime();

        log.info(
                "Received request to fetch customer details. operation={}",
                "FETCH_CUSTOMER_DETAILS"
        );

        try {

            CustomerDetailsDto customerDetailsDto = customersService.fetchCustomerDetails(mobileNumber);

            long durationMs = (System.nanoTime() - startTime) / 1_000_000;

            log.info(
                    "Customer details fetched successfully. operation={}, status={}, durationMs={}",
                    "FETCH_CUSTOMER_DETAILS",
                    200,
                    durationMs
            );

            return ResponseEntity.ok(customerDetailsDto);

        } catch (RuntimeException ex) {

            long durationMs = (System.nanoTime() - startTime) / 1_000_000;

            log.error(
                    "Failed to fetch customer details. operation={}, durationMs={}",
                    "FETCH_CUSTOMER_DETAILS",
                    durationMs,
                    ex
            );

            throw ex;

        }

    }

}
