package com.szewczus.portfolio.skill;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.springframework.test.json.JsonCompareMode.STRICT;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional // rolls back the data added by each test
class SkillApiIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SkillRepository skillRepository;

    @Test
    void returnsSkillsStoredInDatabase() throws Exception {
        skillRepository.saveAllAndFlush(List.of(new Skill("Java", "java"), new Skill("Teamwork", null)));

        mockMvc.perform(get("/api/skills"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        [
                          {"content": "Java", "icon": "java"},
                          {"content": "Teamwork", "icon": null}
                        ]
                        """, STRICT));
    }
}
