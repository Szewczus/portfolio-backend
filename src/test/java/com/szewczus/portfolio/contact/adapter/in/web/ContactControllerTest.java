package com.szewczus.portfolio.contact.adapter.in.web;

import com.szewczus.portfolio.contact.application.SubmitContactMessageUseCase;
import com.szewczus.portfolio.contact.domain.ContactMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.json.JsonCompareMode.STRICT;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ContactController.class)
class ContactControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SubmitContactMessageUseCase submitContactMessage;

    @Test
    void returnsSavedMessage() throws Exception {
        when(submitContactMessage.submit(
                new SubmitContactMessageUseCase.Command("Anna", "Nowak", "anna@example.com", "Hello\nthere")))
                .thenReturn(new ContactMessage("Anna", "Nowak", "anna@example.com", "Hello\nthere",
                        Instant.parse("2026-01-01T12:00:00Z")));

        mockMvc.perform(post("/api/contact")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Anna", "surname": "Nowak", "emailAddressFrom": "anna@example.com", "content": "Hello\\nthere"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(content().json("""
                        {"name": "Anna", "surname": "Nowak", "emailAddressFrom": "anna@example.com",
                         "content": "Hello\\nthere", "createdAt": "2026-01-01T12:00:00Z"}
                        """, STRICT));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{}",
            """
            {"name": "Anna", "surname": "Nowak", "emailAddressFrom": "not-an-email", "content": "Hello"}""",
            """
            {"name": "Anna", "surname": "Nowak", "emailAddressFrom": "", "content": "Hello"}""",
            """
            {"name": "Anna", "surname": "Nowak", "emailAddressFrom": "anna@example.com", "content": "   "}""",
            """
            {"name": " ", "surname": "Nowak", "emailAddressFrom": "anna@example.com", "content": "Hello"}""",
            """
            {"name": "Anna", "surname": " ", "emailAddressFrom": "anna@example.com", "content": "Hello"}""",
            """
            {"name": "Anna", "emailAddressFrom": "anna@example.com", "content": "Hello"}"""
    })
    void rejectsInvalidMessage(String body) throws Exception {
        mockMvc.perform(post("/api/contact").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

        verifyNoInteractions(submitContactMessage);
    }
}
