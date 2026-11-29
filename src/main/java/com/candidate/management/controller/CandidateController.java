package com.candidate.management.controller;

import com.candidate.management.constants.ApiConstants;
import com.candidate.management.dto.request.CandidateRequest;
import com.candidate.management.dto.request.CandidateSearchRequest;
import com.candidate.management.dto.request.CandidateUpdateRequest;
import com.candidate.management.dto.response.CandidatePageResponse;
import com.candidate.management.dto.response.CandidateResponse;
import com.candidate.management.enums.CandidateStatus;
import com.candidate.management.service.CandidateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.Set;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiConstants.CANDIDATES)
@Tag(name = "Candidates", description = "Create, retrieve, search, update, and delete candidate records.")
public class CandidateController {
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
        "id", "firstName", "lastName", "email", "currentRole", "location",
        "yearsOfExperience", "status", "createdAt", "updatedAt"
    );

    private final CandidateService service;

    public CandidateController(CandidateService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Create a candidate")
    public ResponseEntity<CandidateResponse> create(@Valid @RequestBody CandidateRequest request) {
        CandidateResponse created = service.create(request);
        return ResponseEntity.created(URI.create(ApiConstants.CANDIDATES + "/" + created.id()))
            .body(created);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a candidate by ID")
    public CandidateResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping
    @Operation(
        summary = "Search candidates",
        description = "Search by text and combine role, location, skill, status, and experience filters. "
            + "Results are paginated with a maximum page size of 100."
    )
    public CandidatePageResponse search(
        @Valid @ModelAttribute CandidateSearchRequest request,
        @PageableDefault(size = 20, sort = "id") Pageable pageable
    ) {
        pageable.getSort().forEach(order -> {
            if (!ALLOWED_SORT_FIELDS.contains(order.getProperty())) {
                throw new IllegalArgumentException("Unsupported sort field: " + order.getProperty());
            }
        });
        return service.search(request, pageable);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace a candidate")
    public CandidateResponse update(
        @PathVariable Long id,
        @Valid @RequestBody CandidateUpdateRequest request
    ) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a candidate")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
