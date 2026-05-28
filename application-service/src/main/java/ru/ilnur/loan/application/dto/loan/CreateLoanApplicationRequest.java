package ru.ilnur.loan.application.dto.loan;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateLoanApplicationRequest(
        @NotBlank String fullName,
        @NotNull @Min(1) Integer age,
        @NotNull @DecimalMin("1.00") BigDecimal monthlyIncome,
        @NotNull @DecimalMin("1.00") BigDecimal requestedAmount,
        @NotNull @Min(1) Integer termMonths
) {
}