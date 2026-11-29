package com.candidate.management.specification;

import com.candidate.management.dto.request.CandidateSearchRequest;
import com.candidate.management.entity.Candidate;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

public final class CandidateSpecification {
    private CandidateSpecification() {
    }

    public static Specification<Candidate> searchAndFilter(CandidateSearchRequest request) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (hasText(request.search())) {
                String pattern = pattern(request.search());
                predicates.add(criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("firstName")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("lastName")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("email")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("currentRole")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("skills")), pattern)
                ));
            }
            if (hasText(request.role())) {
                predicates.add(criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("currentRole")), pattern(request.role())
                ));
            }
            if (hasText(request.location())) {
                predicates.add(criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("location")), pattern(request.location())
                ));
            }
            if (hasText(request.skill())) {
                predicates.add(criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("skills")), pattern(request.skill())
                ));
            }
            if (request.status() != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), request.status()));
            }
            if (request.minimumExperience() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(
                    root.get("yearsOfExperience"), request.minimumExperience()
                ));
            }
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static String pattern(String value) {
        return "%" + value.trim().toLowerCase(Locale.ROOT) + "%";
    }

    private static boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
