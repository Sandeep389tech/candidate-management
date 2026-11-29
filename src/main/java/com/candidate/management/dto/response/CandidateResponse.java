package com.candidate.management.dto.response;

import com.candidate.management.enums.CandidateStatus;
import java.time.Instant;

public record CandidateResponse(
    Long id,
    String firstName,
    String lastName,
    String email,
    String phone,
    String currentRole,
    String location,
    String skills,
    Integer yearsOfExperience,
    CandidateStatus status,
    Instant createdAt,
    Instant updatedAt
) {
}
