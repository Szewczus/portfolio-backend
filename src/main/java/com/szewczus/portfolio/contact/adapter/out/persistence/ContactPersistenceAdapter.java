package com.szewczus.portfolio.contact.adapter.out.persistence;

import com.szewczus.portfolio.contact.application.ContactMessageStore;
import com.szewczus.portfolio.contact.domain.ContactMessage;
import org.springframework.stereotype.Component;

@Component
class ContactPersistenceAdapter implements ContactMessageStore {

    private final ContactJpaRepository repository;

    ContactPersistenceAdapter(ContactJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void save(ContactMessage message) {
        repository.save(new ContactEntity(message.name(), message.surname(),
                message.emailAddressFrom(), message.content(), message.createdAt()));
    }
}
