package ru.ilnur.loan.application.controller.loan;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.ilnur.loan.application.dto.loan.CreateLoanApplicationRequest;
import ru.ilnur.loan.application.dto.loan.LoanApplicationResponse;
import ru.ilnur.loan.application.service.loan.LoanApplicationService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/applications")
public class LoanApplicationController {

    private final LoanApplicationService loanApplicationService;

    public LoanApplicationController(LoanApplicationService loanApplicationService) {
        this.loanApplicationService = loanApplicationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoanApplicationResponse create(@RequestBody @Valid CreateLoanApplicationRequest request) {
        return loanApplicationService.create(request);
    }

    @GetMapping("/{id}")
    public LoanApplicationResponse findById(@PathVariable UUID id) {
        return loanApplicationService.findById(id);
    }

    @GetMapping
    public List<LoanApplicationResponse> findAll() {
        return loanApplicationService.findAll();
    }

    @PatchMapping("/{id}/cancel")
    public LoanApplicationResponse cancel(@PathVariable UUID id) {
        return loanApplicationService.cancel(id);
    }
}