package com.szewczus.portfolio.about;

import com.szewczus.portfolio.skill.Skill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AboutRepository extends JpaRepository<About, Long> {
    List<About> findAllByOrderByIdAsc();
}
