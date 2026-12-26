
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

        loansService.createLoan(mobileNumber);

        return response(
                HttpStatus.CREATED,
                LoansConstants.STATUS_201,
                LoansConstants.MESSAGE_201
        );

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
    public ResponseEntity<LoansDto> fetchLoanDetails(@RequestHeader("eazybank-correlation-id")
                                                     String correlationId,
                                                     @RequestParam
                                                     @Pattern(regexp = "[0-9]{10}", message = "Mobile number must be 10 digits")
                                                     String mobileNumber) {

        log.debug("eazybank-correlation-id found: {}", correlationId);

        return ResponseEntity.ok(loansService.fetchLoan(mobileNumber));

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
    public ResponseEntity<ResponseDto> updateLoanDetails(@Valid
                                                         @RequestBody
                                                         LoansDto loansDto) {

        boolean isUpdated = loansService.updateLoan(loansDto);

        return isUpdated
                ? response(HttpStatus.OK, LoansConstants.STATUS_200, LoansConstants.MESSAGE_200)
                : response(HttpStatus.EXPECTATION_FAILED, LoansConstants.STATUS_417,
                LoansConstants.MESSAGE_417_UPDATE);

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

        boolean isDeleted = loansService.deleteLoan(mobileNumber);

        return isDeleted
                ? response(HttpStatus.OK, LoansConstants.STATUS_200, LoansConstants.MESSAGE_200)
                : response(HttpStatus.EXPECTATION_FAILED, LoansConstants.STATUS_417,
                LoansConstants.MESSAGE_417_DELETE);

    }

    private ResponseEntity<ResponseDto> response(HttpStatus status, String code, String message) {

        return ResponseEntity.status(status)
                .body(new ResponseDto(code, message));
    }

}
