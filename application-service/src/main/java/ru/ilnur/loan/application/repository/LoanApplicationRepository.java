package ru.ilnur.loan.application.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ilnur.loan.application.domain.LoanApplication;

import java.util.UUID;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, UUID> {
}
