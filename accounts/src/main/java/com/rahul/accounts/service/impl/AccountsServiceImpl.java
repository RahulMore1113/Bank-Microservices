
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
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.ThreadLocalRandom;

@Service
@AllArgsConstructor
public class AccountsServiceImpl implements IAccountsService {

    private final AccountsRepo accountsRepo;
    private final CustomerRepo customerRepo;

    @Override
    @Transactional
    public void createAccount(CustomerDto dto) {

        customerRepo.findByMobileNumber(dto.getMobileNumber())
                .ifPresent(c -> {
                    throw new CustomerAlreadyExistsException(
                            "Customer already registered: " + dto.getMobileNumber());
                });

        accountsRepo.save(createNewAccount(
                customerRepo.save(CustomerMapper.mapToCustomer(dto, new Customer()))
        ));

    }

    private Accounts createNewAccount(Customer customer) {

        return Accounts.builder()
                .customerId(customer.getCustomerId())
                .accountNumber(ThreadLocalRandom.current()
                        .nextLong(1_000_000_000L, 1_900_000_000L))
                .accountType(AccountsConstants.SAVINGS)
                .branchAddress(AccountsConstants.ADDRESS)
                .build();

    }


    @Override
    public CustomerDto fetchAccount(String mobileNumber) {

        Customer customer = customerRepo.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer", "mobileNumber", mobileNumber));

        Accounts account = accountsRepo.findByCustomerId(customer.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Account", "customerId", customer.getCustomerId().toString()));

        CustomerDto dto = CustomerMapper.mapToCustomerDto(customer, new CustomerDto());
        dto.setAccountsDto(AccountsMapper.mapToAccountsDto(account, new AccountsDto()));

        return dto;

    }

    @Override
    @Transactional
    public boolean updateAccount(CustomerDto dto) {

        AccountsDto accountsDto = dto.getAccountsDto();

        if (accountsDto == null)
            return false;

        Accounts account = accountsRepo.findById(accountsDto.getAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Account", "accountNumber", accountsDto.getAccountNumber().toString()));

        AccountsMapper.mapToAccounts(accountsDto, account);
        accountsRepo.save(account);

        Customer customer = customerRepo.findById(account.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer", "customerId", account.getCustomerId().toString()));

        CustomerMapper.mapToCustomer(dto, customer);
        customerRepo.save(customer);

        return true;
    }


    @Override
    @Transactional
    public boolean deleteAccount(String mobileNumber) {

        Customer customer = customerRepo.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer", "mobileNumber", mobileNumber));

        accountsRepo.deleteByCustomerId(customer.getCustomerId());
        customerRepo.delete(customer);

        return true;

    }

}
