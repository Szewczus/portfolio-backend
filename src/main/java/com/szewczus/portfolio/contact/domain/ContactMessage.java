package com.szewczus.portfolio.contact.domain;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Locale;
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

    /** Equal for messages with the same sender address and content, ignoring letter case and whitespace differences. */
    public String fingerprint() {
        var text = (emailAddressFrom + "\n" + content.replaceAll("\\s+", " ")).toLowerCase(Locale.ROOT);
        try {
            var hash = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Every Java platform must support SHA-256", e);
        }
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.strip();
    }
}
