package com.szewczus.portfolio.contact.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface ContactJpaRepository extends JpaRepository<ContactEntity, Long> {
}
