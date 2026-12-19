package com.szewczus.portfolio.experience;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.springframework.test.json.JsonCompareMode.STRICT;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional // rolls back the data added by each test
class ExperienceApiIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ExperienceRepository experienceRepository;

    @Autowired
    private EntityManager entityManager;

    @BeforeEach
    void addExperiences() {
        var previous = new Experience("Old Company", new LocalizedText("Junior Developer", "Młodszy programista"),
                LocalDate.of(2021, 1, 1), LocalDate.of(2023, 2, 28),
                new LocalizedText("Online shop", "Sklep internetowy"));
        previous.addItem(new LocalizedText("Database migration", "Migracja bazy danych"));
        previous.addItem(new LocalizedText("Integration tests", null));
        var current = new Experience("New Company", new LocalizedText("Java Developer", null),
                LocalDate.of(2023, 3, 1), null, new LocalizedText("Banking app", " "));
        experienceRepository.saveAllAndFlush(List.of(previous, current));
        entityManager.clear(); // force reading from the database
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/experiences", "/api/experiences?lang=en"})
    void returnsEnglishTextsNewestFirst(String url) throws Exception {
        mockMvc.perform(get(url))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        [
                          {"companyName": "New Company", "position": "Java Developer",
                           "startDate": "2023-03-01", "endDate": null,
                           "projectDescription": "Banking app", "items": []},
                          {"companyName": "Old Company", "position": "Junior Developer",
                           "startDate": "2021-01-01", "endDate": "2023-02-28",
                           "projectDescription": "Online shop",
                           "items": ["Database migration", "Integration tests"]}
                        ]
                        """, STRICT));
    }

    @Test
    void returnsPolishTextsAndFallsBackToEnglish() throws Exception {
        mockMvc.perform(get("/api/experiences?lang=pl"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        [
                          {"companyName": "New Company", "position": "Java Developer",
                           "startDate": "2023-03-01", "endDate": null,
                           "projectDescription": "Banking app", "items": []},
                          {"companyName": "Old Company", "position": "Młodszy programista",
                           "startDate": "2021-01-01", "endDate": "2023-02-28",
                           "projectDescription": "Sklep internetowy",
                           "items": ["Migracja bazy danych", "Integration tests"]}
                        ]
                        """, STRICT));
    }

    @Test
    void rejectsUnknownLanguage() throws Exception {
        mockMvc.perform(get("/api/experiences?lang=de")).andExpect(status().isBadRequest());
    }
}
