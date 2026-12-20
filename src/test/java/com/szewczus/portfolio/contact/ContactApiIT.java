package com.szewczus.portfolio.contact;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.GenericContainer;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional // rolls back the data added by each test
class ContactApiIT {

    // Test mailbox. Keep the version in sync with compose.yaml
    private static final GenericContainer<?> MAILPIT =
            new GenericContainer<>("axllent/mailpit:v1.35.1").withExposedPorts(1025, 8025);

    @DynamicPropertySource
    static void mailProperties(DynamicPropertyRegistry registry) {
        MAILPIT.start();
        registry.add("spring.mail.host", MAILPIT::getHost);
        registry.add("spring.mail.port", () -> MAILPIT.getMappedPort(1025));
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcClient jdbcClient;

    @Test
    void storesMessageAndSendsEmail() throws Exception {
        mockMvc.perform(post("/api/contact")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Anna", "surname": "Żółć", "emailAddressFrom": "anna@example.com", "content": "Dzień dobry"}
                                """))
                .andExpect(status().isCreated());

        var row = jdbcClient.sql("SELECT * FROM contact").query().singleRow();
        assertThat(row)
                .containsEntry("name", "Anna")
                .containsEntry("surname", "Żółć")
                .containsEntry("email_address_from", "anna@example.com")
                .containsEntry("content", "Dzień dobry");
        assertThat(row.get("created_at")).isNotNull();

        var mail = JsonPath.parse(latestMail());
        assertThat(mail.read("$.Subject", String.class)).isEqualTo("Portfolio: wiadomość od Anna Żółć");
        assertThat(mail.read("$.To[0].Address", String.class)).isEqualTo("owner@example.com");
        assertThat(mail.read("$.ReplyTo[0].Address", String.class)).isEqualTo("anna@example.com");
        assertThat(mail.read("$.Text", String.class)).contains("Dzień dobry");
    }

    @Test
    void rejectsRepeatedMessage() throws Exception {
        send("anna@example.com", "Hello there").andExpect(status().isCreated());

        send("anna@example.com", "Hello there")
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        send("ANNA@example.com", " hello   there ").andExpect(status().isConflict());

        send("anna@example.com", "Another message").andExpect(status().isCreated());
        send("jan@example.com", "Hello there").andExpect(status().isCreated());
        assertThat(jdbcClient.sql("SELECT count(*) FROM contact").query(Long.class).single()).isEqualTo(3);
    }

    private ResultActions send(String email, String text) throws Exception {
        return mockMvc.perform(post("/api/contact")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name": "Anna", "surname": "Nowak", "emailAddressFrom": "%s", "content": "%s"}
                        """.formatted(email, text)));
    }

    private static String latestMail() throws Exception {
        var uri = URI.create("http://%s:%d/api/v1/message/latest"
                .formatted(MAILPIT.getHost(), MAILPIT.getMappedPort(8025)));
        try (var client = HttpClient.newHttpClient()) {
            return client.send(HttpRequest.newBuilder(uri).build(), HttpResponse.BodyHandlers.ofString()).body();
        }
    }
}
