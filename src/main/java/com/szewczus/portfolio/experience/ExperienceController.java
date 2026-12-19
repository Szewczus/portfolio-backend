package com.szewczus.portfolio.experience;

import com.szewczus.portfolio.api.ExperienceApi;
import com.szewczus.portfolio.api.model.ExperienceResponse;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ExperienceController implements ExperienceApi {

    private final ExperienceRepository experienceRepository;

    public ExperienceController(ExperienceRepository experienceRepository) {
        this.experienceRepository = experienceRepository;
    }

    @Override
    public List<ExperienceResponse> getExperiences() {
        return experienceRepository.findAllByOrderByStartDateDescIdDesc().stream()
                .map(ExperienceController::toResponse)
                .toList();
    }

    private static ExperienceResponse toResponse(Experience experience) {
        return new ExperienceResponse()
                .companyName(experience.getCompanyName())
                .position(experience.getPosition())
                .startDate(experience.getStartDate())
                .endDate(experience.getEndDate())
                .projectDescription(experience.getProjectDescription())
                .items(experience.getItems().stream().map(ExperienceItem::getItem).toList());
    }
}
