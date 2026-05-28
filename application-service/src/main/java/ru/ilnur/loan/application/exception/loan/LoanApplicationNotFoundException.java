package ru.ilnur.loan.application.exception.loan;

import java.util.UUID;

public class LoanApplicationNotFoundException extends RuntimeException {

    public LoanApplicationNotFoundException(UUID id) {
        super("Loan application not found: " + id);
    }
}