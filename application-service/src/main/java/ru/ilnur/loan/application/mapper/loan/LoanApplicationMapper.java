package ru.ilnur.loan.application.mapper.loan;

import org.springframework.stereotype.Component;
import ru.ilnur.loan.application.dto.loan.CreateLoanApplicationRequest;
import ru.ilnur.loan.application.dto.loan.LoanApplicationResponse;
import ru.ilnur.loan.application.entity.loan.LoanApplication;
import ru.ilnur.loan.events.ApplicationCreatedEvent;
import ru.ilnur.loan.events.ApplicationStatus;

@Component
public class LoanApplicationMapper {

    public LoanApplication toEntity(CreateLoanApplicationRequest request) {
        LoanApplication application = new LoanApplication();
        application.setFullName(request.fullName());
        application.setAge(request.age());
        application.setMonthlyIncome(request.monthlyIncome());
        application.setRequestedAmount(request.requestedAmount());
        application.setTermMonths(request.termMonths());
        application.setStatus(ApplicationStatus.SCORING);
        return application;
    }

    public LoanApplicationResponse toResponse(LoanApplication application) {
        return new LoanApplicationResponse(
                application.getId(),
                application.getFullName(),
                application.getAge(),
                application.getMonthlyIncome(),
                application.getRequestedAmount(),
                application.getTermMonths(),
                application.getStatus(),
                application.getCreatedAt(),
                application.getUpdatedAt()
        );
    }

    public ApplicationCreatedEvent toCreatedEvent(LoanApplication application) {
        return new ApplicationCreatedEvent(
                application.getId(),
                application.getAge(),
                application.getMonthlyIncome(),
                application.getRequestedAmount(),
                application.getTermMonths(),
                application.getCreatedAt()
        );
    }
}