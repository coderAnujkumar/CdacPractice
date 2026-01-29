package com.resumeai.resume_shortlisting.repository;

import com.resumeai.resume_shortlisting.model.JobDescription;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobDescriptionRepository extends JpaRepository<JobDescription, Long> {
}
