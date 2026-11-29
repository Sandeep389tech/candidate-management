package com.candidate.management.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.candidate.management.dto.request.CandidateRequest;
import com.candidate.management.dto.request.CandidateSearchRequest;
import com.candidate.management.dto.response.CandidatePageResponse;
import com.candidate.management.dto.response.CandidateResponse;
import com.candidate.management.enums.CandidateStatus;
import com.candidate.management.exception.CandidateNotFoundException;
import com.candidate.management.exception.DuplicateEmailException;
import com.candidate.management.service.CandidateService;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CandidateController.class)
class CandidateControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CandidateService service;

    @Test
    void servesTheCandidateWorkspace() throws Exception {
        mockMvc.perform(get("/"))
            .andExpect(status().isOk())
            .andExpect(forwardedUrl("index.html"));
    }

    @Test
    void createsCandidateAndReturnsLocation() throws Exception {
        when(service.create(any(CandidateRequest.class))).thenReturn(response());

        mockMvc.perform(post("/api/candidates")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "firstName": "Ada",
                      "lastName": "Lovelace",
                      "email": "ada.api@example.com",
                      "currentRole": "Software Engineer",
                      "yearsOfExperience": 5,
                      "status": "SCREENING"
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.email").value("ada.api@example.com"))
            .andExpect(header().string("Location", "/api/candidates/1"));
    }

    @Test
    void returnsStructuredValidationErrors() throws Exception {
        mockMvc.perform(post("/api/candidates")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "firstName": "",
                      "lastName": "Lovelace",
                      "email": "not-an-email",
                      "currentRole": "Software Engineer",
                      "yearsOfExperience": -2,
                      "status": "SCREENING"
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors.firstName", containsString("must not be blank")))
            .andExpect(jsonPath("$.errors.email", containsString("well-formed")));
    }

    @Test
    void rejectsUnsupportedSortField() throws Exception {
        mockMvc.perform(get("/api/candidates").param("sort", "password,asc"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void mapsMissingCandidateToNotFoundProblem() throws Exception {
        when(service.get(42L)).thenThrow(new CandidateNotFoundException(42L));

        mockMvc.perform(get("/api/candidates/42"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.title").value("Candidate not found"));
    }

    @Test
    void mapsDuplicateEmailToConflictProblem() throws Exception {
        when(service.create(any(CandidateRequest.class)))
            .thenThrow(new DuplicateEmailException("ada@example.com"));

        mockMvc.perform(post("/api/candidates")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "firstName": "Ada",
                      "lastName": "Lovelace",
                      "email": "ada@example.com",
                      "currentRole": "Software Engineer",
                      "yearsOfExperience": 5,
                      "status": "SCREENING"
                    }
                    """))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.title").value("Duplicate candidate email"));
    }

    @Test
    void capsRequestedPageSizeAtOneHundred() throws Exception {
        when(service.search(any(CandidateSearchRequest.class), any(Pageable.class)))
            .thenReturn(new CandidatePageResponse(List.of(), 0, 100, 0, 0, true, true, true));

        mockMvc.perform(get("/api/candidates").param("size", "500"))
            .andExpect(status().isOk());

        org.mockito.ArgumentCaptor<Pageable> pageable =
            org.mockito.ArgumentCaptor.forClass(Pageable.class);
        verify(service).search(nullable(CandidateSearchRequest.class), pageable.capture());
        Assertions.assertEquals(100, pageable.getValue().getPageSize());
    }

    private CandidateResponse response() {
        Instant timestamp = Instant.parse("2026-01-01T00:00:00Z");
        return new CandidateResponse(
            1L, "Ada", "Lovelace", "ada.api@example.com", null, "Software Engineer",
            null, null, 5, CandidateStatus.SCREENING, timestamp, timestamp
        );
    }
}
