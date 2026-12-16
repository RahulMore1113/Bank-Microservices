
package com.rahul.loans.service.impl;

import com.rahul.loans.constants.LoansConstants;
import com.rahul.loans.dto.LoansDto;
import com.rahul.loans.entity.Loans;
import com.rahul.loans.exception.LoanAlreadyExistsException;
import com.rahul.loans.exception.ResourceNotFoundException;
import com.rahul.loans.mapper.LoansMapper;
import com.rahul.loans.repo.LoansRepo;
import com.rahul.loans.service.ILoansService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.ThreadLocalRandom;

@Service
@AllArgsConstructor
public class LoansServiceImpl implements ILoansService {

    private final LoansRepo loansRepo;

    @Override
    @Transactional
    public void createLoan(String mobileNumber) {

        loansRepo.findByMobileNumber(mobileNumber)
                .ifPresent(loan -> {
                    throw new LoanAlreadyExistsException("Loan already registered with given mobileNumber " + mobileNumber);
                });

        loansRepo.save(createNewLoan(mobileNumber));

    }


    private Loans createNewLoan(String mobileNumber) {

        return Loans.builder()
                .loanNumber(String.valueOf(ThreadLocalRandom.current().nextLong(100_000_000_000L, 1_000_000_000_000L)))
                .mobileNumber(mobileNumber)
                .loanType(LoansConstants.HOME_LOAN)
                .totalLoan(LoansConstants.NEW_LOAN_LIMIT)
                .amountPaid(0)
                .outstandingAmount(LoansConstants.NEW_LOAN_LIMIT)
                .build();

    }

    @Override
    public LoansDto fetchLoan(String mobileNumber) {

        Loans loan = loansRepo.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Loan", "mobileNumber", mobileNumber));

        return LoansMapper.mapToLoansDto(loan, new LoansDto());

    }

    @Override
    @Transactional
    public boolean updateLoan(LoansDto loansDto) {

        Loans loan = loansRepo.findByLoanNumber(loansDto.getLoanNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Loan", "loanNumber", loansDto.getLoanNumber()));

        LoansMapper.mapToLoans(loansDto, loan);
        loansRepo.save(loan);

        return true;

    }

    @Override
    @Transactional
    public boolean deleteLoan(String mobileNumber) {

        Loans loan = loansRepo.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Loan", "mobileNumber", mobileNumber));

        loansRepo.deleteById(loan.getLoanId());

        return true;

    }
}
