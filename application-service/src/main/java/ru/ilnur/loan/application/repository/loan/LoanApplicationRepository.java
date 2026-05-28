package ru.ilnur.loan.application.repository.loan;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ilnur.loan.application.entity.loan.LoanApplication;

import java.util.UUID;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, UUID> {
}