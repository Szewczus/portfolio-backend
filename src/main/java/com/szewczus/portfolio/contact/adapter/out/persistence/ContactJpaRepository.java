package com.szewczus.portfolio.contact.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

interface ContactJpaRepository extends JpaRepository<ContactEntity, Long> {

    /** One atomic statement, so two identical requests at the same time cannot both be saved. Returns 0 for a duplicate. */
    @Transactional
    @Modifying
    @Query(nativeQuery = true, value = """
            INSERT INTO contact (name, surname, email_address_from, content, created_at, fingerprint)
            VALUES (:name, :surname, :emailAddressFrom, :content, :createdAt, :fingerprint)
            ON CONFLICT (fingerprint) DO NOTHING
            """)
    int insertIfNew(@Param("name") String name, @Param("surname") String surname,
                    @Param("emailAddressFrom") String emailAddressFrom, @Param("content") String content,
                    @Param("createdAt") Instant createdAt, @Param("fingerprint") String fingerprint);
}
