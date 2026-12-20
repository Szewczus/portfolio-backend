package com.szewczus.portfolio.about;

import com.szewczus.portfolio.api.AboutApi;
import com.szewczus.portfolio.api.model.AboutResponse;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class AboutController implements AboutApi {
    private final AboutRepository aboutRepository;

    public AboutController(AboutRepository aboutRepository) {
        this.aboutRepository = aboutRepository;
    }

    @Override
    public List<AboutResponse> getAbout() {
        return aboutRepository.findAllByOrderByIdAsc().stream().map(AboutController::toResponse).toList();
    }

    private static AboutResponse toResponse(About about) {
        return new AboutResponse(about.getContent_pl(), about.getContent_en());
    }
}
