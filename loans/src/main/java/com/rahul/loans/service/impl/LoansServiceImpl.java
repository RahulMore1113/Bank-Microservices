
package com.rahul.loans.service.impl;

import com.rahul.loans.constants.LoansConstants;
import com.rahul.loans.dto.LoansDto;
import com.rahul.loans.entity.Loans;
import com.rahul.loans.exception.LoanAlreadyExistsException;
import com.rahul.loans.exception.ResourceNotFoundException;
import com.rahul.loans.mapper.LoansMapper;
import com.rahul.loans.repo.LoansRepo;
import com.rahul.loans.service.ILoansService;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.ThreadLocalRandom;

@Service
@AllArgsConstructor
@Slf4j
public class LoansServiceImpl implements ILoansService {

    private final LoansRepo loansRepo;
    private final MeterRegistry meterRegistry;

    @Override
    @Transactional
    public void createLoan(String mobileNumber) {

        long startTime = System.nanoTime();

        log.info("Initiating loan creation process");

        loansRepo.findByMobileNumber(mobileNumber)
                .ifPresent(loan -> {
                    log.warn("Loan creation rejected: loan already exists");
                    throw new LoanAlreadyExistsException(
                            "Loan already registered with given mobileNumber " + mobileNumber
                    );
                });

        log.debug("No existing loan found. Proceeding with loan creation");

        Loans newLoan = createNewLoan(mobileNumber);

        log.debug("Saving newly generated loan details");

        loansRepo.save(newLoan);

        meterRegistry.counter(
                "loans.operations",
                "operation",
                "created"
        ).increment();

        log.info("Loan creation completed successfully. durationMs={}", getDurationMs(startTime));

    }

    private Loans createNewLoan(String mobileNumber) {

        log.debug("Generating new loan entity");

        return Loans.builder()
                .loanNumber(String.valueOf(
                        ThreadLocalRandom.current()
                                .nextLong(100_000_000_000L, 1_000_000_000_000L)
                ))
                .mobileNumber(mobileNumber)
                .loanType(LoansConstants.HOME_LOAN)
                .totalLoan(LoansConstants.NEW_LOAN_LIMIT)
                .amountPaid(0)
                .outstandingAmount(LoansConstants.NEW_LOAN_LIMIT)
                .build();

    }

    @Override
    @Transactional(readOnly = true)
    public LoansDto fetchLoan(String mobileNumber) {

        long startTime = System.nanoTime();

        log.info("Initiating loan details fetch operation");

        Loans loan = loansRepo.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> {
                    log.warn("Loan details not found for the requested customer");
                    return new ResourceNotFoundException(
                            "Loan", "mobileNumber", mobileNumber
                    );
                });

        log.debug("Loan record retrieved successfully. Proceeding with DTO mapping");

        LoansDto loansDto = LoansMapper.mapToLoansDto(
                loan,
                new LoansDto()
        );

        log.info("Loan details fetched successfully. durationMs={}", getDurationMs(startTime));

        return loansDto;

    }

    @Override
    @Transactional
    public boolean updateLoan(LoansDto loansDto) {

        long startTime = System.nanoTime();

        log.info("Initiating loan details update operation");

        Loans loan = loansRepo.findByLoanNumber(loansDto.getLoanNumber())
                .orElseThrow(() -> {
                    log.warn("Loan update failed: requested loan was not found");
                    return new ResourceNotFoundException(
                            "Loan", "loanNumber", loansDto.getLoanNumber()
                    );
                });

        log.debug("Existing loan record retrieved. Applying requested updates");

        LoansMapper.mapToLoans(loansDto, loan);

        loansRepo.save(loan);

        meterRegistry.counter(
                "loans.operations",
                "operation",
                "updated"
        ).increment();

        log.info("Loan details updated successfully. durationMs={}", getDurationMs(startTime));

        return true;

    }

    @Override
    @Transactional
    public boolean deleteLoan(String mobileNumber) {

        long startTime = System.nanoTime();

        log.info("Initiating loan deletion operation");

        Loans loan = loansRepo.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> {
                    log.warn("Loan deletion failed: requested loan was not found");
                    return new ResourceNotFoundException(
                            "Loan", "mobileNumber", mobileNumber
                    );
                });

        log.debug("Loan record retrieved. Proceeding with deletion");

        loansRepo.deleteById(loan.getLoanId());

        meterRegistry.counter(
                "loans.operations",
                "operation",
                "deleted"
        ).increment();

        log.info("Loan deletion completed successfully. durationMs={}", getDurationMs(startTime));

        return true;

    }

    private long getDurationMs(long startTime) {
        return (System.nanoTime() - startTime) / 1_000_000;
    }

}
