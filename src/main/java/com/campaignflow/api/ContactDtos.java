package com.campaignflow.api;

import com.campaignflow.domain.Contact;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.Instant;
import java.util.UUID;

public final class ContactDtos {

    private ContactDtos() {
    }

    public record CreateContactRequest(
            @NotBlank String externalRef,
            @NotBlank @Email String email,
            @NotBlank String programId
    ) {
    }

    public record ContactResponse(
            UUID id,
            String externalRef,
            String programId,
            String status,
            Instant createdAt
    ) {
        public static ContactResponse from(Contact contact) {
            return new ContactResponse(
                    contact.getId(),
                    contact.getExternalRef(),
                    contact.getProgramId(),
                    contact.getStatus(),
                    contact.getCreatedAt()
            );
        }
    }
}
