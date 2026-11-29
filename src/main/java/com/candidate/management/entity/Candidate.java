package com.candidate.management.entity;

import com.candidate.management.enums.CandidateStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;

@Entity
@Table(name = "candidates", uniqueConstraints = @UniqueConstraint(
    name = "uk_candidate_email",
    columnNames = "email"
))
public class Candidate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String firstName;

    @Column(nullable = false, length = 80)
    private String lastName;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(length = 30)
    private String phone;

    @Column(name = "role_name", nullable = false, length = 120)
    private String currentRole;

    @Column(length = 120)
    private String location;

    @Column(length = 500)
    private String skills;

    @Column(nullable = false)
    private Integer yearsOfExperience;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CandidateStatus status;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected Candidate() {
    }

    public Candidate(
        String firstName, String lastName, String email, String phone, String currentRole,
        String location, String skills, Integer yearsOfExperience, CandidateStatus status
    ) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.currentRole = currentRole;
        this.location = location;
        this.skills = skills;
        this.yearsOfExperience = yearsOfExperience;
        this.status = status;
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getCurrentRole() { return currentRole; }
    public String getLocation() { return location; }
    public String getSkills() { return skills; }
    public Integer getYearsOfExperience() { return yearsOfExperience; }
    public CandidateStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void update(
        String firstName, String lastName, String email, String phone, String currentRole,
        String location, String skills, Integer yearsOfExperience, CandidateStatus status
    ) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.currentRole = currentRole;
        this.location = location;
        this.skills = skills;
        this.yearsOfExperience = yearsOfExperience;
        this.status = status;
        this.updatedAt = Instant.now();
    }
}
