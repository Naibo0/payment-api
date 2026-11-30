package de.atruvia.paymentapi.dto;

import java.time.LocalDateTime;

public record AccountResponse(
        Long id,
        String ownerName,
        Long balanceCents,
        LocalDateTime createdAt
) {
}
