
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
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomersServiceImpl implements ICustomersService {

    private final AccountsRepo accountsRepo;
    private final CustomerRepo customerRepo;
    private final CardsClient cardsClient;
    private final LoansClient loansClient;

    @Override
    @Transactional(readOnly = true)
    public CustomerDetailsDto fetchCustomerDetails(String mobileNumber, String correlationId) {

        Customer customer = customerRepo.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "mobileNumber", mobileNumber));

        Accounts account = accountsRepo.findByCustomerId(customer.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Account", "customerId", customer.getCustomerId().toString()));

        CustomerDetailsDto customerDetailsDto = CustomerMapper.mapToCustomerDetailsDto(customer, new CustomerDetailsDto());
        customerDetailsDto.setAccountsDto(AccountsMapper.mapToAccountsDto(account, new AccountsDto()));

        ResponseEntity<LoansDto> loansResponse = loansClient.fetchLoanDetails(correlationId, mobileNumber);

        ResponseEntity<CardsDto> cardsResponse = cardsClient.fetchCardDetails(correlationId, mobileNumber);

        customerDetailsDto.setLoansDto(getSuccessfulResponseBody(loansResponse));
        customerDetailsDto.setCardsDto(getSuccessfulResponseBody(cardsResponse));

        return customerDetailsDto;

    }

    private <T> T getSuccessfulResponseBody(ResponseEntity<T> response) {

        return response != null && response.getStatusCode().is2xxSuccessful()
                ? response.getBody()
                : null;

    }

}
