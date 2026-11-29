package com.candidate.management.dto.request;

import com.candidate.management.enums.CandidateStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CandidateUpdateRequest(
    @NotBlank @Size(max = 80) String firstName,
    @NotBlank @Size(max = 80) String lastName,
    @NotBlank @Email @Size(max = 254) String email,
    @Size(max = 30) String phone,
    @NotBlank @Size(max = 120) String currentRole,
    @Size(max = 120) String location,
    @Size(max = 500) String skills,
    @NotNull @Min(0) @Max(80) Integer yearsOfExperience,
    @NotNull CandidateStatus status
) {
}
