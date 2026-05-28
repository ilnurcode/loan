package ru.ilnur.loan.application.service.loan;

import org.junit.jupiter.api.Test;
import ru.ilnur.loan.application.dto.loan.CreateLoanApplicationRequest;
import ru.ilnur.loan.application.entity.loan.LoanApplication;
import ru.ilnur.loan.application.exception.common.BadRequestException;
import ru.ilnur.loan.application.kafka.loan.LoanApplicationPublisher;
import ru.ilnur.loan.application.mapper.loan.LoanApplicationMapper;
import ru.ilnur.loan.application.repository.loan.LoanApplicationRepository;
import ru.ilnur.loan.events.ApplicationScoredEvent;
import ru.ilnur.loan.events.ApplicationStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LoanApplicationServiceTest {

    private final LoanApplicationRepository repository = mock(LoanApplicationRepository.class);
    private final LoanApplicationMapper mapper = new LoanApplicationMapper();
    private final LoanApplicationPublisher publisher = mock(LoanApplicationPublisher.class);
    private final LoanApplicationService service = new LoanApplicationService(repository, mapper, publisher);

    @Test
    void createSavesApplicationAndPublishesEvent() {
        UUID applicationId = UUID.randomUUID();
        CreateLoanApplicationRequest request = new CreateLoanApplicationRequest(
                "Ivan Petrov",
                25,
                new BigDecimal("90000"),
                new BigDecimal("500000"),
                24
        );

        when(repository.save(any(LoanApplication.class))).thenAnswer(invocation -> {
            LoanApplication application = invocation.getArgument(0);
            application.setId(applicationId);
            application.setCreatedAt(Instant.now());
            application.setUpdatedAt(Instant.now());
            return application;
        });

        var response = service.create(request);

        assertThat(response.id()).isEqualTo(applicationId);
        assertThat(response.status()).isEqualTo(ApplicationStatus.SCORING);
        verify(publisher).publish(any());
    }

    @Test
    void applyScoringResultChangesStatusOnlyForScoringApplication() {
        UUID applicationId = UUID.randomUUID();
        LoanApplication application = applicationWithStatus(applicationId, ApplicationStatus.SCORING);
        ApplicationScoredEvent event = new ApplicationScoredEvent(
                applicationId,
                ApplicationStatus.APPROVED,
                "Approved by scoring",
                Instant.now()
        );

        when(repository.findById(applicationId)).thenReturn(Optional.of(application));

        service.applyScoringResult(event);

        assertThat(application.getStatus()).isEqualTo(ApplicationStatus.APPROVED);
    }

    @Test
    void cancelThrowsExceptionForFinishedApplication() {
        UUID applicationId = UUID.randomUUID();
        LoanApplication application = applicationWithStatus(applicationId, ApplicationStatus.APPROVED);

        when(repository.findById(applicationId)).thenReturn(Optional.of(application));

        assertThatThrownBy(() -> service.cancel(applicationId))
                .isInstanceOf(BadRequestException.class);
    }

    private LoanApplication applicationWithStatus(UUID applicationId, ApplicationStatus status) {
        LoanApplication application = new LoanApplication();
        application.setId(applicationId);
        application.setFullName("Ivan Petrov");
        application.setAge(25);
        application.setMonthlyIncome(new BigDecimal("90000"));
        application.setRequestedAmount(new BigDecimal("500000"));
        application.setTermMonths(24);
        application.setStatus(status);
        application.setCreatedAt(Instant.now());
        application.setUpdatedAt(Instant.now());
        return application;
    }
}