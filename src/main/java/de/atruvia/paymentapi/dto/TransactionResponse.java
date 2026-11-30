package de.atruvia.paymentapi.dto;

import java.time.LocalDateTime;

public record TransactionResponse(
        Long id,
        Long accountId,
        Long amountCents,
        String reference,
        LocalDateTime createdAt
) {
}
