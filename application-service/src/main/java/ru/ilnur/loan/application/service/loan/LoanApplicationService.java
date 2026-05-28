package ru.ilnur.loan.application.service.loan;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ilnur.loan.application.dto.loan.CreateLoanApplicationRequest;
import ru.ilnur.loan.application.dto.loan.LoanApplicationResponse;
import ru.ilnur.loan.application.entity.loan.LoanApplication;
import ru.ilnur.loan.application.exception.common.BadRequestException;
import ru.ilnur.loan.application.exception.loan.LoanApplicationNotFoundException;
import ru.ilnur.loan.application.kafka.loan.LoanApplicationPublisher;
import ru.ilnur.loan.application.mapper.loan.LoanApplicationMapper;
import ru.ilnur.loan.application.repository.loan.LoanApplicationRepository;
import ru.ilnur.loan.events.ApplicationScoredEvent;
import ru.ilnur.loan.events.ApplicationStatus;

import java.util.List;
import java.util.UUID;

@Service
public class LoanApplicationService {

    private final LoanApplicationRepository repository;
    private final LoanApplicationMapper mapper;
    private final LoanApplicationPublisher publisher;

    public LoanApplicationService(
            LoanApplicationRepository repository,
            LoanApplicationMapper mapper,
            LoanApplicationPublisher publisher
    ) {
        this.repository = repository;
        this.mapper = mapper;
        this.publisher = publisher;
    }

    @Transactional
    public LoanApplicationResponse create(CreateLoanApplicationRequest request) {
        LoanApplication application = mapper.toEntity(request);
        LoanApplication savedApplication = repository.save(application);
        publisher.publish(mapper.toCreatedEvent(savedApplication));
        return mapper.toResponse(savedApplication);
    }

    @Transactional(readOnly = true)
    public LoanApplicationResponse findById(UUID id) {
        return repository.findById(id)
                .map(mapper::toResponse)
                .orElseThrow(() -> new LoanApplicationNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<LoanApplicationResponse> findAll() {
        return repository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional
    public LoanApplicationResponse cancel(UUID id) {
        LoanApplication application = findEntity(id);
        if (application.getStatus() != ApplicationStatus.SCORING) {
            throw new BadRequestException("Only scoring applications can be cancelled");
        }
        application.setStatus(ApplicationStatus.CANCELLED);
        return mapper.toResponse(application);
    }

    @Transactional
    public void applyScoringResult(ApplicationScoredEvent event) {
        LoanApplication application = findEntity(event.applicationId());
        if (application.getStatus() == ApplicationStatus.SCORING) {
            application.setStatus(event.status());
        }
    }

    private LoanApplication findEntity(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new LoanApplicationNotFoundException(id));
    }
}