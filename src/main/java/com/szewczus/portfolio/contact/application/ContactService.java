package com.szewczus.portfolio.contact.application;

import com.szewczus.portfolio.contact.domain.ContactMessage;

import java.time.Clock;

public class ContactService implements SubmitContactMessageUseCase {

    private final ContactMessageStore store;
    private final ContactNotifier notifier;
    private final Clock clock;

    public ContactService(ContactMessageStore store, ContactNotifier notifier, Clock clock) {
        this.store = store;
        this.notifier = notifier;
        this.clock = clock;
    }

    @Override
    public ContactMessage submit(Command command) {
        var message = new ContactMessage(
                command.name(), command.surname(), command.emailAddressFrom(), command.content(), clock.instant());
        if (!store.saveIfNew(message)) {
            throw new DuplicateContactMessageException();
        }
        notifier.notifyAbout(message);
        return message;
    }
}
