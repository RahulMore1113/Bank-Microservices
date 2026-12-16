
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
    public ResponseEntity<ResponseDto> createAccount(@Valid
                                                     @RequestBody
                                                     CustomerDto customerDto) {

        accountsService.createAccount(customerDto);

        return response(
                HttpStatus.CREATED,
                AccountsConstants.STATUS_201,
                AccountsConstants.MESSAGE_201
        );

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
                                                           @Pattern(regexp = "[0-9]{10}", message = "Mobile number must be 10 digits")
                                                           String mobileNumber) {

        return ResponseEntity.ok(accountsService.fetchAccount(mobileNumber));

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
    public ResponseEntity<ResponseDto> updateAccountDetails(@Valid
                                                            @RequestBody
                                                            CustomerDto customerDto) {

        boolean isUpdated = accountsService.updateAccount(customerDto);

        return isUpdated
                ? response(HttpStatus.OK, AccountsConstants.STATUS_200, AccountsConstants.MESSAGE_200)
                : response(HttpStatus.EXPECTATION_FAILED, AccountsConstants.STATUS_417,
                AccountsConstants.MESSAGE_417_UPDATE);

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
                                                            @Pattern(regexp = "[0-9]{10}", message = "Mobile number must be 10 digits")
                                                            String mobileNumber) {

        boolean isDeleted = accountsService.deleteAccount(mobileNumber);

        return isDeleted
                ? response(HttpStatus.OK, AccountsConstants.STATUS_200, AccountsConstants.MESSAGE_200)
                : response(HttpStatus.EXPECTATION_FAILED, AccountsConstants.STATUS_417,
                AccountsConstants.MESSAGE_417_DELETE);

    }

    private ResponseEntity<ResponseDto> response(HttpStatus status, String code, String message) {

        return ResponseEntity
                .status(status)
                .body(new ResponseDto(code, message));

    }

}
