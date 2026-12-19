package com.szewczus.portfolio.experience;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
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

    @Test
    void returnsExperiencesWithItemsNewestFirst() throws Exception {
        var previous = new Experience("Old Company", "Junior Developer",
                LocalDate.of(2021, 1, 1), LocalDate.of(2023, 2, 28), "Online shop");
        previous.addItem("REST API");
        previous.addItem("Database migration");
        previous.addItem("Integration tests");
        var current = new Experience("New Company", "Java Developer",
                LocalDate.of(2023, 3, 1), null, "Banking app");
        experienceRepository.saveAllAndFlush(List.of(previous, current));
        entityManager.clear(); // force reading from the database

        mockMvc.perform(get("/api/experiences"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        [
                          {"companyName": "New Company", "position": "Java Developer",
                           "startDate": "2023-03-01", "endDate": null,
                           "projectDescription": "Banking app", "items": []},
                          {"companyName": "Old Company", "position": "Junior Developer",
                           "startDate": "2021-01-01", "endDate": "2023-02-28",
                           "projectDescription": "Online shop",
                           "items": ["REST API", "Database migration", "Integration tests"]}
                        ]
                        """, STRICT));
    }
}
