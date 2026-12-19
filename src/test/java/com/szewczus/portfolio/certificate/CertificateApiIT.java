package com.szewczus.portfolio.certificate;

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
class CertificateApiIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CertificateRepository certificateRepository;

    @Test
    void returnsCertificatesStoredInDatabase() throws Exception {
        certificateRepository.saveAllAndFlush(List.of(
                new Certificate("Java", "https://example.com/java", "Java certificate"),
                new Certificate("Spring", "https://example.com/spring", "Spring certificate")));

        mockMvc.perform(get("/api/certificates"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        [
                          {"name": "Java", "link": "https://example.com/java", "alt": "Java certificate"},
                          {"name": "Spring", "link": "https://example.com/spring", "alt": "Spring certificate"}
                        ]
                        """, STRICT));
    }
}
