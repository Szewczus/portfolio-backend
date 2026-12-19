package com.szewczus.portfolio.contact.adapter.out.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "contact")
class ContactEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String surname;

    private String emailAddressFrom;

    private String content;

    private Instant createdAt;

    protected ContactEntity() {
        // required by JPA
    }

    ContactEntity(String name, String surname, String emailAddressFrom, String content, Instant createdAt) {
        this.name = name;
        this.surname = surname;
        this.emailAddressFrom = emailAddressFrom;
        this.content = content;
        this.createdAt = createdAt;
    }
}
