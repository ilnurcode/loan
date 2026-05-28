package ru.ilnur.loan.application.controller.loan;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.ilnur.loan.application.dto.loan.CreateLoanApplicationRequest;
import ru.ilnur.loan.application.dto.loan.LoanApplicationResponse;
import ru.ilnur.loan.application.service.loan.LoanApplicationService;
import ru.ilnur.loan.events.ApplicationStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LoanApplicationController.class)
@AutoConfigureMockMvc(addFilters = false)
class LoanApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LoanApplicationService loanApplicationService;

    @Test
    void createReturnsCreatedApplication() throws Exception {
        UUID applicationId = UUID.randomUUID();
        LoanApplicationResponse response = new LoanApplicationResponse(
                applicationId,
                "Ivan Petrov",
                30,
                new BigDecimal("90000"),
                new BigDecimal("500000"),
                24,
                ApplicationStatus.SCORING,
                Instant.now(),
                Instant.now()
        );

        when(loanApplicationService.create(any(CreateLoanApplicationRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Ivan Petrov",
                                  "age": 30,
                                  "monthlyIncome": 90000,
                                  "requestedAmount": 500000,
                                  "termMonths": 24
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(applicationId.toString()))
                .andExpect(jsonPath("$.status").value("SCORING"));
    }
}