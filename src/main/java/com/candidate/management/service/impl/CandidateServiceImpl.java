package com.candidate.management.service.impl;

import com.candidate.management.dto.request.CandidateRequest;
import com.candidate.management.dto.request.CandidateSearchRequest;
import com.candidate.management.dto.request.CandidateUpdateRequest;
import com.candidate.management.dto.response.CandidatePageResponse;
import com.candidate.management.dto.response.CandidateResponse;
import com.candidate.management.entity.Candidate;
import com.candidate.management.exception.CandidateNotFoundException;
import com.candidate.management.exception.DuplicateEmailException;
import com.candidate.management.mapper.CandidateMapper;
import com.candidate.management.repository.CandidateRepository;
import com.candidate.management.service.CandidateService;
import com.candidate.management.specification.CandidateSpecification;
import java.util.Locale;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CandidateServiceImpl implements CandidateService {
    private static final Logger log = LoggerFactory.getLogger(CandidateServiceImpl.class);

    private final CandidateRepository repository;
    private final CandidateMapper mapper;

    public CandidateServiceImpl(CandidateRepository repository, CandidateMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public CandidateResponse create(CandidateRequest request) {
        String email = normalizeEmail(request.email());
        validateUniqueEmail(email, null);
        Candidate candidate = mapper.toEntity(request, email);
        try {
            return mapper.toResponse(repository.save(candidate));
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateEmailException(email);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public CandidateResponse get(Long id) {
        return mapper.toResponse(find(id));
    }

    @Override
    @Transactional(readOnly = true)
    public CandidatePageResponse search(CandidateSearchRequest request, Pageable pageable) {
        if (request.minimumExperience() != null && request.minimumExperience() < 0) {
            throw new IllegalArgumentException("minimumExperience must be zero or greater");
        }
        return mapper.toPageResponse(
            repository.findAll(CandidateSpecification.searchAndFilter(request), pageable)
        );
    }

    @Override
    @Transactional
    public CandidateResponse update(Long id, CandidateUpdateRequest request) {
        Candidate candidate = find(id);
        String email = normalizeEmail(request.email());
        validateUniqueEmail(email, id);
        mapper.updateEntity(candidate, request, email);
        try {
            return mapper.toResponse(repository.save(candidate));
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateEmailException(email);
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        repository.delete(find(id));
        log.info("Deleted candidate id={}", id);
    }

    private Candidate find(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new CandidateNotFoundException(id));
    }

    private void validateUniqueEmail(String email, Long candidateId) {
        Optional<Candidate> existing = repository.findByEmailIgnoreCase(email);
        if (existing.isPresent() && !existing.get().getId().equals(candidateId)) {
            throw new DuplicateEmailException(email);
        }
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
