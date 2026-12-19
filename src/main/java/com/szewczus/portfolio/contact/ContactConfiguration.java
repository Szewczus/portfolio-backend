package com.szewczus.portfolio.contact;

import com.szewczus.portfolio.contact.application.ContactMessageStore;
import com.szewczus.portfolio.contact.application.ContactNotifier;
import com.szewczus.portfolio.contact.application.ContactService;
import com.szewczus.portfolio.contact.application.SubmitContactMessageUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/** Connects the application core to its adapters, so the core itself stays free of Spring. */
@Configuration
class ContactConfiguration {

    @Bean
    SubmitContactMessageUseCase submitContactMessageUseCase(ContactMessageStore store, ContactNotifier notifier) {
        return new ContactService(store, notifier, Clock.systemUTC());
    }
}
