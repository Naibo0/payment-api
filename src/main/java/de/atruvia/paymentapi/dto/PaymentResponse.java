package de.atruvia.paymentapi.dto;

public record PaymentResponse(
        Long transactionId,
        Long accountId,
        Long amountCents,
        String reference,
        Long remainingBalanceCents
) {
}
