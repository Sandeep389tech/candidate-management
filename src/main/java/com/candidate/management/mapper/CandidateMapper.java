package com.candidate.management.mapper;

import com.candidate.management.dto.request.CandidateRequest;
import com.candidate.management.dto.request.CandidateUpdateRequest;
import com.candidate.management.dto.response.CandidatePageResponse;
import com.candidate.management.dto.response.CandidateResponse;
import com.candidate.management.entity.Candidate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
public class CandidateMapper {
    public Candidate toEntity(CandidateRequest request, String normalizedEmail) {
        return new Candidate(
            request.firstName().trim(),
            request.lastName().trim(),
            normalizedEmail,
            trimToNull(request.phone()),
            request.currentRole().trim(),
            trimToNull(request.location()),
            trimToNull(request.skills()),
            request.yearsOfExperience(),
            request.status()
        );
    }

    public void updateEntity(Candidate candidate, CandidateUpdateRequest request, String normalizedEmail) {
        candidate.update(
            request.firstName().trim(),
            request.lastName().trim(),
            normalizedEmail,
            trimToNull(request.phone()),
            request.currentRole().trim(),
            trimToNull(request.location()),
            trimToNull(request.skills()),
            request.yearsOfExperience(),
            request.status()
        );
    }

    public CandidateResponse toResponse(Candidate candidate) {
        return new CandidateResponse(
            candidate.getId(),
            candidate.getFirstName(),
            candidate.getLastName(),
            candidate.getEmail(),
            candidate.getPhone(),
            candidate.getCurrentRole(),
            candidate.getLocation(),
            candidate.getSkills(),
            candidate.getYearsOfExperience(),
            candidate.getStatus(),
            candidate.getCreatedAt(),
            candidate.getUpdatedAt()
        );
    }

    public CandidatePageResponse toPageResponse(Page<Candidate> page) {
        List<CandidateResponse> content = page.getContent().stream()
            .map(this::toResponse)
            .toList();
        return new CandidatePageResponse(
            content,
            page.getNumber(),
            page.getSize(),
            page.getTotalElements(),
            page.getTotalPages(),
            page.isFirst(),
            page.isLast(),
            page.isEmpty()
        );
    }

    private static String trimToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }
}
