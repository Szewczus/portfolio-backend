package com.szewczus.portfolio.skill;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.json.JsonCompareMode.STRICT;

@WebMvcTest(SkillController.class)
class SkillControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SkillRepository skillRepository;

    @Test
    void returnsContentAndIconOfEachSkill() throws Exception {
        when(skillRepository.findAllByOrderByIdAsc())
                .thenReturn(List.of(new Skill("Java", "java"), new Skill("Teamwork", null)));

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
