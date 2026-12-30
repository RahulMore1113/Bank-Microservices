
package com.rahul.loans.controller;

import com.rahul.loans.constants.LoansConstants;
import com.rahul.loans.dto.ErrorResponseDto;
import com.rahul.loans.dto.LoansDto;
import com.rahul.loans.dto.ResponseDto;
import com.rahul.loans.service.ILoansService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "CRUD REST APIs for Loans in EazyBank",
        description = "CRUD REST APIs to create, update, fetch and delete loan details"
)
@RestController
@RequestMapping(path = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
@AllArgsConstructor
@Validated
@Slf4j
public class LoansController {

    private final ILoansService loansService;

    @Operation(
            summary = "Create Loan REST API",
            description = "REST API to create a new loan inside EazyBank"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "HTTP Status CREATED"),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))
            )
    })
    @PostMapping("/create")
    public ResponseEntity<ResponseDto> createLoan(@RequestParam
                                                  @Pattern(regexp = "[0-9]{10}", message = "Mobile number must be 10 digits")
                                                  String mobileNumber) {

        long startTime = System.nanoTime();

        log.info("Received request to create loan");

        try {
            loansService.createLoan(mobileNumber);

            log.info("Loan creation completed successfully. durationMs={}", getDurationMs(startTime));

            return response(
                    HttpStatus.CREATED,
                    LoansConstants.STATUS_201,
                    LoansConstants.MESSAGE_201
            );

        } catch (RuntimeException ex) {
            log.error("Loan creation failed. durationMs={}",
                    getDurationMs(startTime), ex);
            throw ex;
        }

    }

    @Operation(
            summary = "Fetch Loan Details REST API",
            description = "REST API to fetch loan details based on a mobile number"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "HTTP Status OK"),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))
            )
    })
    @GetMapping("/fetch")
    public ResponseEntity<LoansDto> fetchLoanDetails(@RequestParam
                                                     @Pattern(regexp = "[0-9]{10}", message = "Mobile number must be 10 digits")
                                                     String mobileNumber) {

        long startTime = System.nanoTime();

        log.info("Received request to fetch loan details");

        try {
            LoansDto loansDto = loansService.fetchLoan(mobileNumber);

            log.info("Loan details fetched successfully. durationMs={}", getDurationMs(startTime));

            log.debug("Loan details fetch operation completed");

            return ResponseEntity.ok(loansDto);

        } catch (RuntimeException ex) {
            log.error("Loan details fetch failed. durationMs={}",
                    getDurationMs(startTime), ex);
            throw ex;
        }

    }

    @Operation(
            summary = "Update Loan Details REST API",
            description = "REST API to update loan details based on a loan number"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "HTTP Status OK"),
            @ApiResponse(
                    responseCode = "417",
                    description = "Expectation Failed",
                    content = @Content(schema = @Schema(implementation = ResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))
            )
    })
    @PutMapping("/update")
    public ResponseEntity<ResponseDto> updateLoanDetails(@Valid @RequestBody LoansDto loansDto) {

        long startTime = System.nanoTime();

        log.info("Received request to update loan details");

        try {
            boolean isUpdated = loansService.updateLoan(loansDto);

            if (isUpdated) {
                log.info("Loan details updated successfully. durationMs={}", getDurationMs(startTime));

                return response(
                        HttpStatus.OK,
                        LoansConstants.STATUS_200,
                        LoansConstants.MESSAGE_200
                );

            }

            log.warn("Loan details update was not successful. durationMs={}", getDurationMs(startTime));

            return response(
                    HttpStatus.EXPECTATION_FAILED,
                    LoansConstants.STATUS_417,
                    LoansConstants.MESSAGE_417_UPDATE
            );

        } catch (RuntimeException ex) {
            log.error("Loan details update failed. durationMs={}",
                    getDurationMs(startTime), ex);
            throw ex;
        }

    }

    @Operation(
            summary = "Delete Loan Details REST API",
            description = "REST API to delete loan details based on a mobile number"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "HTTP Status OK"),
            @ApiResponse(
                    responseCode = "417",
                    description = "Expectation Failed",
                    content = @Content(schema = @Schema(implementation = ResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))
            )
    })
    @DeleteMapping("/delete")
    public ResponseEntity<ResponseDto> deleteLoanDetails(@RequestParam
                                                         @Pattern(regexp = "[0-9]{10}", message = "Mobile number must be 10 digits")
                                                         String mobileNumber) {

        long startTime = System.nanoTime();

        log.info("Received request to delete loan details");

        try {
            boolean isDeleted = loansService.deleteLoan(mobileNumber);

            if (isDeleted) {
                log.info("Loan details deleted successfully. durationMs={}", getDurationMs(startTime));

                return response(
                        HttpStatus.OK,
                        LoansConstants.STATUS_200,
                        LoansConstants.MESSAGE_200
                );

            }

            log.warn("Loan details deletion was not successful. durationMs={}", getDurationMs(startTime));

            return response(
                    HttpStatus.EXPECTATION_FAILED,
                    LoansConstants.STATUS_417,
                    LoansConstants.MESSAGE_417_DELETE
            );

        } catch (RuntimeException ex) {
            log.error("Loan details deletion failed. durationMs={}",
                    getDurationMs(startTime), ex);
            throw ex;
        }

    }

    private ResponseEntity<ResponseDto> response(HttpStatus status, String code, String message) {

        log.debug("Preparing API response. status={}, code={}", status, code);

        return ResponseEntity
                .status(status)
                .body(new ResponseDto(code, message));

    }

    private long getDurationMs(long startTime) {
        return (System.nanoTime() - startTime) / 1_000_000;
    }

}
