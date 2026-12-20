package com.szewczus.portfolio.contact.application;

/** The same sender has already sent the same content. */
public class DuplicateContactMessageException extends RuntimeException {

    public DuplicateContactMessageException() {
        super("This message has already been sent");
    }
}
