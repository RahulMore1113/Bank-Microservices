
package com.rahul.accounts.service.impl;

import com.rahul.accounts.dto.AccountsDto;
import com.rahul.accounts.dto.CardsDto;
import com.rahul.accounts.dto.CustomerDetailsDto;
import com.rahul.accounts.dto.LoansDto;
import com.rahul.accounts.entity.Accounts;
import com.rahul.accounts.entity.Customer;
import com.rahul.accounts.exception.ResourceNotFoundException;
import com.rahul.accounts.mapper.AccountsMapper;
import com.rahul.accounts.mapper.CustomerMapper;
import com.rahul.accounts.repo.AccountsRepo;
import com.rahul.accounts.repo.CustomerRepo;
import com.rahul.accounts.service.ICustomersService;
import com.rahul.accounts.service.client.CardsClient;
import com.rahul.accounts.service.client.LoansClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomersServiceImpl implements ICustomersService {

    private final AccountsRepo accountsRepo;
    private final CustomerRepo customerRepo;
    private final CardsClient cardsClient;
    private final LoansClient loansClient;

    @Override
    @Transactional(readOnly = true)
    public CustomerDetailsDto fetchCustomerDetails(String mobileNumber) {

        long startTime = System.nanoTime();

        log.info(
                "Starting customer details retrieval. operation={}",
                "FETCH_CUSTOMER_DETAILS"
        );

        Customer customer = customerRepo.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> {
                    log.warn(
                            "Customer not found. operation={}",
                            "FETCH_CUSTOMER_DETAILS"
                    );

                    return new ResourceNotFoundException(
                            "Customer", "mobileNumber", mobileNumber
                    );
                });

        log.debug("Customer record retrieved successfully.");

        Accounts account = accountsRepo.findByCustomerId(
                        customer.getCustomerId())
                .orElseThrow(() -> {
                    log.warn(
                            "Account not found for existing customer. operation={}",
                            "FETCH_CUSTOMER_DETAILS"
                    );

                    return new ResourceNotFoundException(
                            "Account",
                            "customerId",
                            customer.getCustomerId().toString()
                    );
                });

        log.debug("Account record retrieved successfully.");

        CustomerDetailsDto customerDetailsDto =
                CustomerMapper.mapToCustomerDetailsDto(
                        customer,
                        new CustomerDetailsDto()
                );

        customerDetailsDto.setAccountsDto(
                AccountsMapper.mapToAccountsDto(
                        account,
                        new AccountsDto()
                )
        );

        log.debug("Customer and account DTO mapping completed successfully.");

        // Fetch Loans Microservice details
        ResponseEntity<LoansDto> loansResponse = callDownstreamService(
                "LOANS",
                () -> loansClient.fetchLoanDetails(mobileNumber)
        );

        // Fetch Cards Microservice details
        ResponseEntity<CardsDto> cardsResponse = callDownstreamService(
                "CARDS",
                () -> cardsClient.fetchCardDetails(mobileNumber)
        );

        // Map successful downstream responses
        customerDetailsDto.setLoansDto(getSuccessfulResponseBody(loansResponse, "LOANS"));

        customerDetailsDto.setCardsDto(getSuccessfulResponseBody(cardsResponse, "CARDS"));

        log.info(
                "Customer details retrieval completed successfully. operation={}, durationMs={}",
                "FETCH_CUSTOMER_DETAILS",
                getDurationMs(startTime)
        );

        return customerDetailsDto;

    }

    /**
     * Calls downstream microservices and logs execution details.
     */
    private <T> ResponseEntity<T> callDownstreamService(String serviceName, Supplier<ResponseEntity<T>> serviceCall) {

        long startTime = System.nanoTime();

        log.info(
                "Initiating downstream service call. targetService={}, operation={}",
                serviceName,
                "FETCH_CUSTOMER_DETAILS"
        );

        try {

            ResponseEntity<T> response = serviceCall.get();

            long durationMs = getDurationMs(startTime);

            if (response == null) {

                log.warn(
                        "Downstream service returned null response. targetService={}, durationMs={}",
                        serviceName,
                        durationMs
                );

                return null;

            }

            log.info(
                    "Downstream service call completed. targetService={}, status={}, durationMs={}",
                    serviceName,
                    response.getStatusCode().value(),
                    durationMs
            );

            return response;

        } catch (RuntimeException ex) {

            log.error(
                    "Downstream service call failed. targetService={}, exceptionType={}, durationMs={}",
                    serviceName,
                    ex.getClass().getSimpleName(),
                    getDurationMs(startTime)
            );

            throw ex;

        }

    }

    /**
     * Extracts response body only when downstream service returns HTTP 2xx.
     */
    private <T> T getSuccessfulResponseBody(ResponseEntity<T> response, String serviceName) {

        if (response == null) {

            log.warn(
                    "Unable to extract response body. Downstream response is null. targetService={}",
                    serviceName
            );

            return null;

        }

        if (!response.getStatusCode().is2xxSuccessful()) {

            log.warn(
                    "Downstream service returned unsuccessful HTTP status. targetService={}, status={}",
                    serviceName,
                    response.getStatusCode().value()
            );

            return null;

        }

        if (response.getBody() == null) {

            log.warn(
                    "Downstream service returned successful status with empty response body. targetService={}, status={}",
                    serviceName,
                    response.getStatusCode().value()
            );

            return null;

        }

        log.debug(
                "Successfully extracted downstream response body. targetService={}",
                serviceName
        );

        return response.getBody();

    }

    /**
     * Calculates operation execution time in milliseconds.
     */
    private long getDurationMs(long startTime) {

        return (System.nanoTime() - startTime) / 1_000_000;

    }

}
