package com.szewczus.portfolio.contact.application;

import com.szewczus.portfolio.contact.domain.ContactMessage;

/** Output port: what the application needs from a storage. */
public interface ContactMessageStore {

    void save(ContactMessage message);
}
