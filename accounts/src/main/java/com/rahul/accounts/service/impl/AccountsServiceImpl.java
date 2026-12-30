
package com.rahul.accounts.service.impl;

import com.rahul.accounts.constants.AccountsConstants;
import com.rahul.accounts.dto.AccountsDto;
import com.rahul.accounts.dto.CustomerDto;
import com.rahul.accounts.entity.Accounts;
import com.rahul.accounts.entity.Customer;
import com.rahul.accounts.exception.CustomerAlreadyExistsException;
import com.rahul.accounts.exception.ResourceNotFoundException;
import com.rahul.accounts.mapper.AccountsMapper;
import com.rahul.accounts.mapper.CustomerMapper;
import com.rahul.accounts.repo.AccountsRepo;
import com.rahul.accounts.repo.CustomerRepo;
import com.rahul.accounts.service.IAccountsService;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.ThreadLocalRandom;

@Service
@AllArgsConstructor
@Slf4j
public class AccountsServiceImpl implements IAccountsService {

    private final AccountsRepo accountsRepo;
    private final CustomerRepo customerRepo;
    private final MeterRegistry meterRegistry;

    @Override
    @Transactional
    public void createAccount(CustomerDto dto) {

        long startTime = System.nanoTime();

        log.info("Starting customer and account creation. operation={}",
                "CREATE_ACCOUNT");

        customerRepo.findByMobileNumber(dto.getMobileNumber())
                .ifPresent(customer -> {
                    log.warn(
                            "Customer registration rejected because customer already exists. operation={}",
                            "CREATE_ACCOUNT"
                    );

                    throw new CustomerAlreadyExistsException(
                            "Customer already registered: " + dto.getMobileNumber());
                });

        log.debug("Customer does not exist. Proceeding with customer creation.");

        Customer customer = customerRepo.save(
                CustomerMapper.mapToCustomer(dto, new Customer())
        );

        log.debug("Customer record saved successfully.");

        Accounts account = createNewAccount(customer);

        accountsRepo.save(account);

        log.debug("Account record saved successfully.");

        meterRegistry.counter(
                "accounts.operations",
                "operation", "created"
        ).increment();

        log.info(
                "Customer and account created successfully. operation={}, durationMs={}",
                "CREATE_ACCOUNT",
                getDurationMs(startTime)
        );

    }

    private Accounts createNewAccount(Customer customer) {

        log.debug("Creating new account entity.");

        Accounts account = Accounts.builder()
                .customerId(customer.getCustomerId())
                .accountNumber(ThreadLocalRandom.current()
                        .nextLong(1_000_000_000L, 1_900_000_000L))
                .accountType(AccountsConstants.SAVINGS)
                .branchAddress(AccountsConstants.ADDRESS)
                .build();

        log.debug("New account entity created successfully.");

        return account;

    }

    @Override
    public CustomerDto fetchAccount(String mobileNumber) {

        long startTime = System.nanoTime();

        log.info("Starting customer account retrieval. operation={}",
                "FETCH_ACCOUNT");

        Customer customer = customerRepo.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> {
                    log.warn(
                            "Customer not found during account retrieval. operation={}",
                            "FETCH_ACCOUNT"
                    );

                    return new ResourceNotFoundException(
                            "Customer", "mobileNumber", mobileNumber);
                });

        log.debug("Customer record retrieved successfully.");

        Accounts account = accountsRepo.findByCustomerId(
                        customer.getCustomerId())
                .orElseThrow(() -> {
                    log.warn(
                            "Account not found for existing customer. operation={}",
                            "FETCH_ACCOUNT"
                    );

                    return new ResourceNotFoundException(
                            "Account",
                            "customerId",
                            customer.getCustomerId().toString()
                    );
                });

        log.debug("Account record retrieved successfully.");

        CustomerDto dto = CustomerMapper.mapToCustomerDto(
                customer, new CustomerDto());

        dto.setAccountsDto(
                AccountsMapper.mapToAccountsDto(account, new AccountsDto())
        );

        log.info(
                "Customer account details retrieved successfully. operation={}, durationMs={}",
                "FETCH_ACCOUNT",
                getDurationMs(startTime)
        );

        return dto;

    }

    @Override
    @Transactional
    public boolean updateAccount(CustomerDto dto) {

        long startTime = System.nanoTime();

        log.info("Starting customer account update. operation={}",
                "UPDATE_ACCOUNT");

        AccountsDto accountsDto = dto.getAccountsDto();

        if (accountsDto == null) {

            log.warn(
                    "Account update rejected because account details are missing. operation={}",
                    "UPDATE_ACCOUNT"
            );

            return false;

        }

        Accounts account = accountsRepo.findById(
                        accountsDto.getAccountNumber())
                .orElseThrow(() -> {
                    log.warn(
                            "Account not found during update operation. operation={}",
                            "UPDATE_ACCOUNT"
                    );

                    return new ResourceNotFoundException(
                            "Account",
                            "accountNumber",
                            accountsDto.getAccountNumber().toString()
                    );
                });

        log.debug("Account record retrieved for update.");

        AccountsMapper.mapToAccounts(accountsDto, account);

        accountsRepo.save(account);

        log.debug("Account record updated successfully.");

        Customer customer = customerRepo.findById(account.getCustomerId())
                .orElseThrow(() -> {
                    log.warn(
                            "Customer not found during account update. operation={}",
                            "UPDATE_ACCOUNT"
                    );

                    return new ResourceNotFoundException(
                            "Customer",
                            "customerId",
                            account.getCustomerId().toString()
                    );
                });

        CustomerMapper.mapToCustomer(dto, customer);

        customerRepo.save(customer);

        log.debug("Customer record updated successfully.");

        meterRegistry.counter(
                "accounts.operations",
                "operation", "updated"
        ).increment();

        log.info(
                "Customer account updated successfully. operation={}, durationMs={}",
                "UPDATE_ACCOUNT",
                getDurationMs(startTime)
        );

        return true;

    }

    @Override
    @Transactional
    public boolean deleteAccount(String mobileNumber) {

        long startTime = System.nanoTime();

        log.info("Starting customer account deletion. operation={}",
                "DELETE_ACCOUNT");

        Customer customer = customerRepo.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> {
                    log.warn(
                            "Customer not found during account deletion. operation={}",
                            "DELETE_ACCOUNT"
                    );

                    return new ResourceNotFoundException(
                            "Customer", "mobileNumber", mobileNumber);
                });

        log.debug("Customer record retrieved for deletion.");

        accountsRepo.deleteByCustomerId(customer.getCustomerId());

        log.debug("Customer account records deleted successfully.");

        customerRepo.delete(customer);

        log.debug("Customer record deleted successfully.");

        meterRegistry.counter(
                "accounts.operations",
                "operation", "deleted"
        ).increment();

        log.info(
                "Customer and account deleted successfully. operation={}, durationMs={}",
                "DELETE_ACCOUNT",
                getDurationMs(startTime)
        );

        return true;

    }

    private long getDurationMs(long startTime) {
        return (System.nanoTime() - startTime) / 1_000_000;
    }

}
