package com.candidate.management.service;

import com.candidate.management.dto.request.CandidateRequest;
import com.candidate.management.dto.request.CandidateSearchRequest;
import com.candidate.management.dto.request.CandidateUpdateRequest;
import com.candidate.management.dto.response.CandidatePageResponse;
import com.candidate.management.dto.response.CandidateResponse;
import org.springframework.data.domain.Pageable;

public interface CandidateService {
    CandidateResponse create(CandidateRequest request);

    CandidateResponse get(Long id);

    CandidatePageResponse search(CandidateSearchRequest request, Pageable pageable);

    CandidateResponse update(Long id, CandidateUpdateRequest request);

    void delete(Long id);
}
