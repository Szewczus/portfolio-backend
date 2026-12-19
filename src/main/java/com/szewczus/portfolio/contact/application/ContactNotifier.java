package com.szewczus.portfolio.contact.application;

import com.szewczus.portfolio.contact.domain.ContactMessage;

/** Output port: tells the site owner about a new message. */
public interface ContactNotifier {

    /** Best effort: the message is already saved, so a delivery problem must not throw. */
    void notifyAbout(ContactMessage message);
}
