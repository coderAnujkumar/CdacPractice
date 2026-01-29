package com.resumeai.resume_shortlisting.repository;

import com.resumeai.resume_shortlisting.model.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidateRepository extends JpaRepository<Candidate, Long> {
}
