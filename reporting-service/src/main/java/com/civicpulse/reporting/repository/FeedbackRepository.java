package com.civicpulse.reporting.repository;
import com.civicpulse.reporting.domain.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
public interface FeedbackRepository extends JpaRepository<Feedback,Long>{}
