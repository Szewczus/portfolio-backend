package com.szewczus.portfolio.contact.adapter.out.mail;

import com.szewczus.portfolio.contact.application.ContactNotifier;
import com.szewczus.portfolio.contact.domain.ContactMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
class ContactMailAdapter implements ContactNotifier {

    private static final Logger log = LoggerFactory.getLogger(ContactMailAdapter.class);

    private final JavaMailSender mailSender;
    private final String from;
    private final String to;

    ContactMailAdapter(JavaMailSender mailSender,
                       @Value("${contact.mail.from}") String from,
                       @Value("${contact.mail.to}") String to) {
        this.mailSender = mailSender;
        this.from = from;
        this.to = to;
    }

    @Override
    public void notifyAbout(ContactMessage message) {
        try {
            mailSender.send(toMail(message));
        } catch (MailException e) {
            log.error("Contact message was saved, but the notification email could not be sent", e);
        }
    }

    private SimpleMailMessage toMail(ContactMessage message) {
        var mail = new SimpleMailMessage();
        mail.setFrom(from);
        mail.setTo(to);
        mail.setReplyTo(message.emailAddressFrom());
        mail.setSubject(singleLine("Portfolio: wiadomość od %s %s".formatted(message.name(), message.surname())));
        mail.setText("""
                Imię i nazwisko: %s %s
                E-mail: %s

                %s
                """.formatted(message.name(), message.surname(), message.emailAddressFrom(), message.content()));
        return mail;
    }

    /** Line breaks in a subject could be used to inject extra mail headers. */
    private static String singleLine(String text) {
        return text.replaceAll("[\\p{Cntrl}\\u2028\\u2029]+", " ");
    }
}
