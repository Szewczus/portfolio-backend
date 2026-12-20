package com.szewczus.portfolio.contact.application;

import com.szewczus.portfolio.contact.domain.ContactMessage;

/** Input port: what the outside world can ask the application to do. */
public interface SubmitContactMessageUseCase {

    /**
     * Saves the message and returns it as stored.
     *
     * @throws DuplicateContactMessageException if the same sender has already sent the same content
     */
    ContactMessage submit(Command command);

    record Command(String name, String surname, String emailAddressFrom, String content) {
    }
}
