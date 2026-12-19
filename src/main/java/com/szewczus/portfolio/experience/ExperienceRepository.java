package com.szewczus.portfolio.experience;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExperienceRepository extends JpaRepository<Experience, Long> {

    // Loads the items in the same query instead of one extra query per experience
    @EntityGraph(attributePaths = "items")
    List<Experience> findAllByOrderByStartDateDescIdDesc();
}
