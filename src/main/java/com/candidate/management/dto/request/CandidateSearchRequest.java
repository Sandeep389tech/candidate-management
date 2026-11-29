package com.candidate.management.dto.request;

import com.candidate.management.enums.CandidateStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record CandidateSearchRequest(
    @Size(max = 200) String search,
    @Size(max = 120) String role,
    @Size(max = 120) String location,
    @Size(max = 120) String skill,
    CandidateStatus status,
    @Min(0) @Max(80) Integer minimumExperience
) {
}
