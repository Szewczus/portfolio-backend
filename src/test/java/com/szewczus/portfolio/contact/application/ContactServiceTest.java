package com.szewczus.portfolio.contact.application;

import com.szewczus.portfolio.contact.domain.ContactMessage;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

// No Spring and no mocks: the output ports are simply lists
class ContactServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-01T12:00:00Z");

    private final List<ContactMessage> saved = new ArrayList<>();
    private final List<ContactMessage> notified = new ArrayList<>();
    private final ContactService service =
            new ContactService(saved::add, notified::add, Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void savesTrimmedMessageWithCurrentTimeAndNotifies() {
        var result = service.submit(
                new SubmitContactMessageUseCase.Command(" Anna ", " Nowak ", "anna@example.com", " Hello\n"));

        assertThat(result).isEqualTo(new ContactMessage("Anna", "Nowak", "anna@example.com", "Hello", NOW));
        assertThat(saved).containsExactly(result);
        assertThat(notified).containsExactly(result);
    }

    @Test
    void rejectsDuplicateWithoutNotifying() {
        var duplicates = new ContactService(message -> false, notified::add, Clock.fixed(NOW, ZoneOffset.UTC));

        assertThatExceptionOfType(DuplicateContactMessageException.class).isThrownBy(() -> duplicates.submit(
                new SubmitContactMessageUseCase.Command("Anna", "Nowak", "anna@example.com", "Hello")));

        assertThat(notified).isEmpty();
    }

    @Test
    void rejectsBlankContent() {
        assertThatIllegalArgumentException().isThrownBy(() ->
                service.submit(new SubmitContactMessageUseCase.Command("Anna", "Nowak", "anna@example.com", "  ")));

        assertThat(saved).isEmpty();
        assertThat(notified).isEmpty();
    }
}
