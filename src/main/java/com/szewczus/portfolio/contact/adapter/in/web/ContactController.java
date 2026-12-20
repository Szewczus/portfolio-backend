package com.szewczus.portfolio.contact.adapter.in.web;

import com.szewczus.portfolio.api.ContactApi;
import com.szewczus.portfolio.api.model.ContactRequest;
import com.szewczus.portfolio.api.model.ContactResponse;
import com.szewczus.portfolio.contact.application.DuplicateContactMessageException;
import com.szewczus.portfolio.contact.application.SubmitContactMessageUseCase;
import com.szewczus.portfolio.contact.domain.ContactMessage;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.ZoneOffset;

@RestController
class ContactController implements ContactApi {

    private static final Logger log = LoggerFactory.getLogger(ContactController.class);

    private final SubmitContactMessageUseCase submitContactMessage;
    private final ContactRateLimiter rateLimiter;
    private final HttpServletRequest httpRequest;

    ContactController(SubmitContactMessageUseCase submitContactMessage, ContactRateLimiter rateLimiter,
                      HttpServletRequest httpRequest) {
        this.submitContactMessage = submitContactMessage;
        this.rateLimiter = rateLimiter;
        this.httpRequest = httpRequest;
    }

    @Override
    public ContactResponse submitContactMessage(ContactRequest request) {
        if (request.getWebsite() != null && !request.getWebsite().isBlank()) {
            // Looks like a success, so that the bot does not learn it was detected
            log.warn("Ignored a contact message with the honypot field filled in");
            return toResponse(new ContactMessage(request.getName(), request.getSurname(),
                    request.getEmailAddressFrom(), request.getContent(), Instant.now()));
        }
        if (!rateLimiter.tryAcquire(httpRequest.getRemoteAddr())) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Too many messages, try again later");
        }
        return toResponse(submitContactMessage.submit(new SubmitContactMessageUseCase.Command(
                request.getName(), request.getSurname(), request.getEmailAddressFrom(), request.getContent())));
    }

    @ExceptionHandler
    ProblemDetail handleDuplicate(DuplicateContactMessageException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    private static ContactResponse toResponse(ContactMessage message) {
        return new ContactResponse(message.name(), message.surname(), message.emailAddressFrom(),
                message.content(), message.createdAt().atOffset(ZoneOffset.UTC));
    }
}
