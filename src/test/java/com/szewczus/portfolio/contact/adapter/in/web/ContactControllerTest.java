package com.szewczus.portfolio.contact.adapter.in.web;

import com.szewczus.portfolio.contact.application.SubmitContactMessageUseCase;
import com.szewczus.portfolio.contact.domain.ContactMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.json.JsonCompareMode.STRICT;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ContactController.class)
class ContactControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SubmitContactMessageUseCase submitContactMessage;

    @MockitoBean
    private ContactRateLimiter rateLimiter;

    @BeforeEach
    void allowMessages() {
        when(rateLimiter.tryAcquire(any())).thenReturn(true);
    }

    @Test
    void rejectsTooManyMessages() throws Exception {
        when(rateLimiter.tryAcquire("127.0.0.1")).thenReturn(false);

        mockMvc.perform(post("/api/contact")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Anna", "surname": "Nowak", "emailAddressFrom": "anna@example.com", "content": "Hello"}
                                """))
                .andExpect(status().isTooManyRequests())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

        verifyNoInteractions(submitContactMessage);
    }

    @Test
    void pretendsToAcceptMessageFromBot() throws Exception {
        mockMvc.perform(post("/api/contact")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Anna", "surname": "Nowak", "emailAddressFrom": "anna@example.com", "content": "Hello",
                                 "website": "https://spam.example.com"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.content").value("Hello"))
                .andExpect(jsonPath("$.website").doesNotExist());

        verifyNoInteractions(submitContactMessage);
    }

    // The real form always sends the hidden field, but empty
    @Test
    void acceptsEmptyHoneypot() throws Exception {
        when(submitContactMessage.submit(any())).thenReturn(new ContactMessage(
                "Anna", "Nowak", "anna@example.com", "Hello", Instant.parse("2026-01-01T12:00:00Z")));

        mockMvc.perform(post("/api/contact")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Anna", "surname": "Nowak", "emailAddressFrom": "anna@example.com", "content": "Hello",
                                 "website": ""}
                                """))
                .andExpect(status().isCreated());

        verify(submitContactMessage).submit(any());
    }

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
            {"name": "Anna", "emailAddressFrom": "anna@example.com", "content": "Hello"}""",
            """
            {"name": "<script>alert(1)</script>", "surname": "Nowak", "emailAddressFrom": "anna@example.com", "content": "Hello"}""",
            """
            {"name": "Anna", "surname": "<img src=x onerror=alert(1)>", "emailAddressFrom": "anna@example.com", "content": "Hello"}""",
            """
            {"name": "Anna\\r\\nBcc: victim@example.com", "surname": "Nowak", "emailAddressFrom": "anna@example.com", "content": "Hello"}""",
            """
            {"name": "Anna", "surname": "Nowak", "emailAddressFrom": "\\"<script>\\"@example.com", "content": "Hello"}""",
            """
            {"name": "Anna", "surname": "Nowak", "emailAddressFrom": "anna@example.com", "content": "Hello\\n<script>alert(1)</script>"}""",
            """
            {"name": "Anna", "surname": "Nowak", "emailAddressFrom": "anna@example.com", "content": "<svg/onload=alert(1)>"}""",
            """
            {"name": "Anna", "surname": "Nowak", "emailAddressFrom": "anna@example.com", "content": "Hello\\u0000"}"""
    })
    void rejectsInvalidMessage(String body) throws Exception {
        mockMvc.perform(post("/api/contact").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

        verifyNoInteractions(submitContactMessage);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '`', textBlock = """
            Żółć        | Kowalska-Nowak | anna.nowak+cv@example.com | Budżet < 5000 zł & start > maj <3
            Jean Pierre | O'Brien        | o'brien@mail.example.com  | Dzień dobry 👋 1 < 2
            J. R.       | D’Arcy         | jr_1@example.co.uk        | What's "new"?
            """)
    void acceptsOrdinaryText(String name, String surname, String email, String text) throws Exception {
        when(submitContactMessage.submit(new SubmitContactMessageUseCase.Command(name, surname, email, text)))
                .thenReturn(new ContactMessage(name, surname, email, text, Instant.parse("2026-01-01T12:00:00Z")));

        mockMvc.perform(post("/api/contact")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "%s", "surname": "%s", "emailAddressFrom": "%s", "content": "%s"}
                                """.formatted(name, surname, email, text.replace("\"", "\\\""))))
                .andExpect(status().isCreated());
    }
}
