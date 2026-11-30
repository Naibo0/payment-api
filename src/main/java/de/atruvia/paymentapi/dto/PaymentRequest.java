package de.atruvia.paymentapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PaymentRequest(
       @NotNull(message = "Betrag darf nicht Null sein")
       @Positive(message = "Betrag muss größer asl 0 sein")
       Long amountCents,

       @NotBlank(message = "Verwendungszweck darf nicht leer sein")
       String reference
) {
}
