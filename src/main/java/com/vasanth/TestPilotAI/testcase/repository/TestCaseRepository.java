package com.vasanth.TestPilotAI.testcase.repository;

import com.vasanth.TestPilotAI.testcase.entity.TestCase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TestCaseRepository extends JpaRepository<TestCase, Long> {
    long countByRiskScoreGreaterThanEqual(int riskScore);
    long countByDuplicateStatus(String duplicateStatus);

}