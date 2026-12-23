package com.vasanth.TestPilotAI.requirement.repository;
import com.vasanth.TestPilotAI.requirement.entity.Requirement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RequirementRepository extends JpaRepository<Requirement, Long> {
}