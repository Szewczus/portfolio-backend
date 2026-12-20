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

    private String fingerprint;

    protected ContactEntity() {
        // required by JPA
    }
}
