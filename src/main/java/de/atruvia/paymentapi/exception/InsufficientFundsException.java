package de.atruvia.paymentapi.exception;

public class InsufficientFundsException extends RuntimeException{

    public InsufficientFundsException(Long accountId, Long balanceCents, Long requestedCents){
        super("Nicht genügend Guthaben auf Konto " + accountId
                + " (Verfügbar: " + balanceCents + " Cent, Angefragt: "
                + requestedCents + " Cent).");
    }
}
