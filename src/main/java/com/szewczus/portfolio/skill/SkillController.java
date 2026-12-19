package com.szewczus.portfolio.skill;

import com.szewczus.portfolio.api.SkillsApi;
import com.szewczus.portfolio.api.model.SkillResponse;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class SkillController implements SkillsApi {

    private final SkillRepository skillRepository;

    public SkillController(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    public List<SkillResponse> getSkills() {
        return skillRepository.findAllByOrderByIdAsc().stream()
                .map(SkillController::toResponse)
                .toList();
    }

    private static SkillResponse toResponse(Skill skill) {
        return new SkillResponse(skill.getContent()).icon(skill.getIcon());
    }
}
