package com.candidate.management.dto.response;

import java.util.List;

public record CandidatePageResponse(
    List<CandidateResponse> content,
    int number,
    int size,
    long totalElements,
    int totalPages,
    boolean first,
    boolean last,
    boolean empty
) {
}
