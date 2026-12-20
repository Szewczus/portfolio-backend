package com.szewczus.portfolio.contact.application;

import com.szewczus.portfolio.contact.domain.ContactMessage;

/** Output port: what the application needs from a storage. */
public interface ContactMessageStore {

    /** Returns false, saving nothing, if a message with the same fingerprint already exists. */
    boolean saveIfNew(ContactMessage message);
}
