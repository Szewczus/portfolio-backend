package com.szewczus.portfolio.contact.domain;

import java.time.Instant;
import java.util.Objects;

/** A message sent through the contact form. Always complete and trimmed. */
public record ContactMessage(
        String name, String surname, String emailAddressFrom, String content, Instant createdAt) {

    public ContactMessage {
        name = requireText(name, "name");
        surname = requireText(surname, "surname");
        emailAddressFrom = requireText(emailAddressFrom, "emailAddressFrom");
        content = requireText(content, "content");
        Objects.requireNonNull(createdAt, "createdAt");
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.strip();
    }
}
