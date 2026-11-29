package com.campaignflow.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ContactRepository extends JpaRepository<Contact, UUID> {

    List<Contact> findTop50ByOrderByCreatedAtDesc();

    boolean existsByExternalRef(String externalRef);
}
