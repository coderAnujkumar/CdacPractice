package com.resumeai.resume_shortlisting.repository;

import com.resumeai.resume_shortlisting.model.CandidateScore;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CandidateScoreRepository extends JpaRepository<CandidateScore, Long> {
	List<CandidateScore> findByJobDescriptionIdOrderByScoreDesc(Long jobId);
	long countByScoreGreaterThanEqual(int score);

	@Query("SELECT AVG(c.score) FROM CandidateScore c")
	double getAverageScore();

	@Query("SELECT MAX(c.score) FROM CandidateScore c")
	Integer getMaxScore();

}
