package com.civicpulse.reporting.repository;
import com.civicpulse.reporting.domain.MetricEvent;
import org.springframework.data.jpa.repository.JpaRepository;
public interface MetricEventRepository extends JpaRepository<MetricEvent,Long>{}
