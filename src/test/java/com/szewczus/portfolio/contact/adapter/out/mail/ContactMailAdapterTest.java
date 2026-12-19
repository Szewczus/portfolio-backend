package com.szewczus.portfolio.contact.adapter.out.mail;

import com.szewczus.portfolio.contact.domain.ContactMessage;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ContactMailAdapterTest {

    private final JavaMailSender mailSender = mock(JavaMailSender.class);
    private final ContactMailAdapter adapter =
            new ContactMailAdapter(mailSender, "portfolio@example.com", "owner@example.com");

    @Test
    void keepsSubjectInOneLine() {
        adapter.notifyAbout(message("Anna\r\nBcc: victim@example.com"));

        var mail = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(mail.capture());
        assertThat(mail.getValue().getSubject())
                .isEqualTo("Portfolio: wiadomość od Anna Bcc: victim@example.com Nowak");
    }

    @Test
    void doesNotFailWhenMailCannotBeSent() {
        doThrow(new MailSendException("SMTP server is down")).when(mailSender).send(any(SimpleMailMessage.class));

        assertThatCode(() -> adapter.notifyAbout(message("Anna"))).doesNotThrowAnyException();
    }

    private static ContactMessage message(String name) {
        return new ContactMessage(name, "Nowak", "anna@example.com", "Hello", Instant.parse("2026-01-01T12:00:00Z"));
    }
}
