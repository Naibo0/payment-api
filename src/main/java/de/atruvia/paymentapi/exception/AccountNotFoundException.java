package de.atruvia.paymentapi.exception;

public class AccountNotFoundException extends RuntimeException {
    public AccountNotFoundException(Long accountId) {
        super("Konto mit ID " + accountId + " wurde nicht gefunden.");
    }
}
