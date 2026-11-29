package com.candidate.management.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.candidate.management.dto.request.CandidateRequest;
import com.candidate.management.dto.request.CandidateSearchRequest;
import com.candidate.management.entity.Candidate;
import com.candidate.management.enums.CandidateStatus;
import com.candidate.management.mapper.CandidateMapper;
import com.candidate.management.repository.CandidateRepository;
import com.candidate.management.service.impl.CandidateServiceImpl;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class CandidateServiceTest {
    @Mock
    private CandidateRepository repository;

    private CandidateServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new CandidateServiceImpl(repository, new CandidateMapper());
    }

    @Test
    void normalizesEmailAndTrimsTextWhenCreatingCandidate() {
        when(repository.findByEmailIgnoreCase("ada@example.com")).thenReturn(Optional.empty());
        when(repository.save(any(Candidate.class))).thenAnswer(invocation -> invocation.getArgument(0));
        CandidateRequest request = new CandidateRequest(
            " Ada ", " Lovelace ", " ADA@EXAMPLE.COM ", " 555-0100 ",
            " Software Engineer ", " Bangalore ", " Java, Spring ", 5, CandidateStatus.SCREENING
        );

        var response = service.create(request);

        ArgumentCaptor<Candidate> saved = ArgumentCaptor.forClass(Candidate.class);
        verify(repository).save(saved.capture());
        assertEquals("ada@example.com", response.email());
        assertEquals("Ada", saved.getValue().getFirstName());
        assertEquals("Bangalore", saved.getValue().getLocation());
    }

    @Test
    void rejectsNegativeMinimumExperienceBeforeQueryingRepository() {
        CandidateSearchRequest request =
            new CandidateSearchRequest(null, null, null, null, null, -1);

        assertThrows(IllegalArgumentException.class, () ->
            service.search(request, PageRequest.of(0, 20)));
    }
}
