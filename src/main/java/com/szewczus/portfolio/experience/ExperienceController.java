package com.szewczus.portfolio.experience;

import com.szewczus.portfolio.api.ExperienceApi;
import com.szewczus.portfolio.api.model.ExperienceResponse;
import com.szewczus.portfolio.api.model.Language;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ExperienceController implements ExperienceApi {

    private final ExperienceRepository experienceRepository;

    public ExperienceController(ExperienceRepository experienceRepository) {
        this.experienceRepository = experienceRepository;
    }

    @Override
    public List<ExperienceResponse> getExperiences(Language lang) {
        return experienceRepository.findAllByOrderByStartDateDescIdDesc().stream()
                .map(experience -> toResponse(experience, lang))
                .toList();
    }

    private static ExperienceResponse toResponse(Experience experience, Language lang) {
        return new ExperienceResponse()
                .companyName(experience.getCompanyName())
                .position(text(experience.getPosition(), lang))
                .startDate(experience.getStartDate())
                .endDate(experience.getEndDate())
                .projectDescription(text(experience.getProjectDescription(), lang))
                .items(experience.getItems().stream().map(item -> text(item.getItem(), lang)).toList());
    }

    private static String text(LocalizedText text, Language lang) {
        return switch (lang) {
            case EN -> text.en();
            case PL -> text.polishOrEnglish();
        };
    }
}
