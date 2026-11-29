package com.campaignflow.api;

import com.campaignflow.domain.Contact;
import com.campaignflow.domain.ContactRepository;
import com.campaignflow.messaging.ContactEventPublisher;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/contacts")
public class ContactController {

    private final ContactRepository repository;
    private final ContactEventPublisher publisher;

    public ContactController(ContactRepository repository, ContactEventPublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    @PostMapping
    public ResponseEntity<ContactDtos.ContactResponse> create(
            @RequestBody @Valid ContactDtos.CreateContactRequest request) {

        // Import lại cùng một file không được tạo contact thứ hai: chống trùng bằng external_ref.
        if (repository.existsByExternalRef(request.externalRef())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        Contact contact = new Contact(
                UUID.randomUUID(),
                request.externalRef(),
                sha256(request.email()),
                "ACTIVE",
                request.programId(),
                Instant.now()
        );
        repository.save(contact);
        publisher.publish(contact);
        return ResponseEntity.status(HttpStatus.CREATED).body(ContactDtos.ContactResponse.from(contact));
    }

    @GetMapping
    public List<ContactDtos.ContactResponse> list() {
        return repository.findTop50ByOrderByCreatedAtDesc()
                .stream()
                .map(ContactDtos.ContactResponse::from)
                .toList();
    }

    private static String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.toLowerCase().getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 không có sẵn", e);
        }
    }
}
