
package com.rahul.accounts.controller;

import com.rahul.accounts.constants.AccountsConstants;
import com.rahul.accounts.dto.CustomerDto;
import com.rahul.accounts.dto.ErrorResponseDto;
import com.rahul.accounts.dto.ResponseDto;
import com.rahul.accounts.service.IAccountsService;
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
        name = "CRUD REST APIs for Accounts in EazyBank",
        description = "CRUD REST APIs to create, update, fetch and delete account details"
)
@RestController
@RequestMapping(path = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
@AllArgsConstructor
@Validated
@Slf4j
public class AccountsController {

    private final IAccountsService accountsService;

    @Operation(
            summary = "Create Account REST API",
            description = "REST API to create a new customer and account inside EazyBank"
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
    public ResponseEntity<ResponseDto> createAccount(@Valid @RequestBody CustomerDto customerDto) {

        long startTime = System.currentTimeMillis();

        log.info("Received request to create a new customer account.");

        try {
            accountsService.createAccount(customerDto);

            log.info(
                    "Account creation completed successfully. operation={}, status={}, durationMs={}",
                    "CREATE_ACCOUNT",
                    HttpStatus.CREATED.value(),
                    System.currentTimeMillis() - startTime
            );

            return response(
                    HttpStatus.CREATED,
                    AccountsConstants.STATUS_201,
                    AccountsConstants.MESSAGE_201
            );

        } catch (RuntimeException ex) {

            log.error(
                    "Account creation failed. operation={}, durationMs={}",
                    "CREATE_ACCOUNT",
                    System.currentTimeMillis() - startTime,
                    ex
            );

            throw ex;

        }

    }

    @Operation(
            summary = "Fetch Account Details REST API",
            description = "REST API to fetch customer and account details based on a mobile number"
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
    public ResponseEntity<CustomerDto> fetchAccountDetails(@RequestParam
                                                           @Pattern(
                                                                   regexp = "[0-9]{10}",
                                                                   message = "Mobile number must be 10 digits"
                                                           )
                                                           String mobileNumber) {

        long startTime = System.currentTimeMillis();

        log.info("Received request to fetch account details.");

        try {
            CustomerDto customerDto = accountsService.fetchAccount(mobileNumber);

            log.info(
                    "Account details fetched successfully. operation={}, status={}, durationMs={}",
                    "FETCH_ACCOUNT",
                    HttpStatus.OK.value(),
                    System.currentTimeMillis() - startTime
            );

            return ResponseEntity.ok(customerDto);

        } catch (RuntimeException ex) {

            log.error(
                    "Failed to fetch account details. operation={}, durationMs={}",
                    "FETCH_ACCOUNT",
                    System.currentTimeMillis() - startTime,
                    ex
            );

            throw ex;

        }

    }

    @Operation(
            summary = "Update Account Details REST API",
            description = "REST API to update customer and account details based on an account number"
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
    public ResponseEntity<ResponseDto> updateAccountDetails(@Valid @RequestBody CustomerDto customerDto) {

        long startTime = System.currentTimeMillis();

        log.info("Received request to update customer account.");

        try {
            boolean isUpdated = accountsService.updateAccount(customerDto);

            if (isUpdated) {

                log.info(
                        "Account updated successfully. operation={}, status={}, durationMs={}",
                        "UPDATE_ACCOUNT",
                        HttpStatus.OK.value(),
                        System.currentTimeMillis() - startTime
                );

                return response(
                        HttpStatus.OK,
                        AccountsConstants.STATUS_200,
                        AccountsConstants.MESSAGE_200
                );

            }

            log.warn(
                    "Account update operation was unsuccessful. operation={}, status={}, durationMs={}",
                    "UPDATE_ACCOUNT",
                    HttpStatus.EXPECTATION_FAILED.value(),
                    System.currentTimeMillis() - startTime
            );

            return response(
                    HttpStatus.EXPECTATION_FAILED,
                    AccountsConstants.STATUS_417,
                    AccountsConstants.MESSAGE_417_UPDATE

            );

        } catch (RuntimeException ex) {

            log.error(
                    "Account update failed due to an unexpected exception. operation={}, durationMs={}",
                    "UPDATE_ACCOUNT",
                    System.currentTimeMillis() - startTime,
                    ex
            );

            throw ex;

        }

    }

    @Operation(
            summary = "Delete Account and Customer Details REST API",
            description = "REST API to delete customer and account details based on a mobile number"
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
    public ResponseEntity<ResponseDto> deleteAccountDetails(@RequestParam
                                                            @Pattern(
                                                                    regexp = "[0-9]{10}",
                                                                    message = "Mobile number must be 10 digits"
                                                            )
                                                            String mobileNumber) {

        long startTime = System.currentTimeMillis();

        log.info("Received request to delete customer account.");

        try {
            boolean isDeleted = accountsService.deleteAccount(mobileNumber);

            if (isDeleted) {

                log.info(
                        "Account deleted successfully. operation={}, status={}, durationMs={}",
                        "DELETE_ACCOUNT",
                        HttpStatus.OK.value(),
                        System.currentTimeMillis() - startTime
                );

                return response(
                        HttpStatus.OK,
                        AccountsConstants.STATUS_200,
                        AccountsConstants.MESSAGE_200
                );

            }

            log.warn(
                    "Account deletion operation was unsuccessful. operation={}, status={}, durationMs={}",
                    "DELETE_ACCOUNT",
                    HttpStatus.EXPECTATION_FAILED.value(),
                    System.currentTimeMillis() - startTime
            );

            return response(
                    HttpStatus.EXPECTATION_FAILED,
                    AccountsConstants.STATUS_417,
                    AccountsConstants.MESSAGE_417_DELETE

            );

        } catch (RuntimeException ex) {

            log.error(
                    "Account deletion failed due to an unexpected exception. operation={}, durationMs={}",
                    "DELETE_ACCOUNT",
                    System.currentTimeMillis() - startTime,
                    ex
            );

            throw ex;

        }

    }

    private ResponseEntity<ResponseDto> response(HttpStatus status, String code, String message) {

        log.debug(
                "Preparing API response. status={}, responseCode={}",
                status.value(),
                code
        );

        return ResponseEntity
                .status(status)
                .body(new ResponseDto(code, message));

    }

}
