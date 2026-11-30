package de.atruvia.paymentapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record CreateAccountRequest(
        @NotBlank(message = "Kontoinhaber darf nicht leer sein")
        String ownerName,

        @NotNull(message = "Startguthaben darf nicht null sein")
        @PositiveOrZero(message = "Startguthaben darf nicht negativ sein")
        Long initialBalanceCents
        ) {
}
