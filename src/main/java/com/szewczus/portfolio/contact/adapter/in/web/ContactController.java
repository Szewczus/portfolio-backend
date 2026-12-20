package com.szewczus.portfolio.contact.adapter.in.web;

import com.szewczus.portfolio.api.ContactApi;
import com.szewczus.portfolio.api.model.ContactRequest;
import com.szewczus.portfolio.api.model.ContactResponse;
import com.szewczus.portfolio.contact.application.DuplicateContactMessageException;
import com.szewczus.portfolio.contact.application.SubmitContactMessageUseCase;
import com.szewczus.portfolio.contact.domain.ContactMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;

import java.time.ZoneOffset;

@RestController
class ContactController implements ContactApi {

    private final SubmitContactMessageUseCase submitContactMessage;

    ContactController(SubmitContactMessageUseCase submitContactMessage) {
        this.submitContactMessage = submitContactMessage;
    }

    @Override
    public ContactResponse submitContactMessage(ContactRequest request) {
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
