package de.atruvia.paymentapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.atruvia.paymentapi.domain.Account;
import de.atruvia.paymentapi.dto.AccountResponse;
import de.atruvia.paymentapi.dto.CreateAccountRequest;
import de.atruvia.paymentapi.dto.PaymentRequest;
import de.atruvia.paymentapi.dto.PaymentResponse;
import de.atruvia.paymentapi.exception.AccountNotFoundException;
import de.atruvia.paymentapi.exception.InsufficientFundsException;
import de.atruvia.paymentapi.repository.AccountRepository;
import java.util.Optional;

import de.atruvia.paymentapi.repository.PaymentTransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class) //Startet Mockito (ohne langsamen Spring-Webserver!)
class AccountServiceTest {
    @Mock //Der Statist (Attrappe): Keine echte Datenbank dahinter
    private AccountRepository accountRepository;

    @Mock
    private PaymentTransactionRepository paymentTransactionRepository;

    @InjectMocks //Der echte Prüfling: Bekommt den Mock automatisch in den Konstruktor
    private AccountService accountService;

    @Test
    void createAccount_shouldSaveAndReturnResponse(){
        //ARRANGE (Bühne & Abfang-Netz aufbauen)
        CreateAccountRequest request = new CreateAccountRequest("Max Mustermann", 10000L);
        Account savedAccount = new Account("Max Mustermann", 10000L);

        //Abfang-Netz: Wenn save() gerufen wird, liefere sofort savedAccount zurück
        when(accountRepository.save(any(Account.class))).thenReturn(savedAccount);

        //ACT (Echten Service-Code ausführen)
        AccountResponse response = accountService.createAccount(request);

        //ASSERT & VERIFY (Ergebnis & Arbeitsweise prüfen)
        assertEquals("Max Mustermann", response.ownerName());
        assertEquals(10000L, response.balanceCents());

        //Überwachungskamera: Hat der Service wirklich save() aufgerufen?
        verify(accountRepository).save(any(Account.class));
    }

    @Test
    void getAccountById_shouldReturnAccount_whenExists(){
        //ARRANGE
        Account existing = new Account("Erika Musterfrau", 5000L);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(existing));

        //ACT
        AccountResponse response = accountService.getAccountByID(1L);

        //ASSERT
        assertEquals("Erika Musterfrau", response.ownerName());
        assertEquals(5000L, response.balanceCents());
    }

    @Test
    void getAccountById_shouldThrowException_whenNotFound(){
        //ARRANGE (Bühne: Fach 999 ist leer)
        when(accountRepository.findById(999L)).thenReturn(Optional.empty());

        //ACT & ASSERT (Reaktion des echten Services prüfen)
        assertThrows(AccountNotFoundException.class, () -> accountService.getAccountByID(999L));
    }

    @Test
    void debitAccount_shouldReduceBalanceAndSaveTransaction_whenFundsSufficient(){
        //ARRANGE
        Account account = new Account("Max Mustermann", 10000L);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(paymentTransactionRepository.save(any())).thenAnswer
                (invocation -> invocation.getArgument(0));

        //ACT
        PaymentResponse response = accountService.debitAccount(1L,
                new PaymentRequest(2500L, "Einkauf"));

        //ASSERT
        assertEquals(7500L, account.getBalanceCents());
        assertEquals(7500L, response.remainingBalanceCents());
        assertEquals(-2500L, response.amountCents());
    }

    @Test
    void debitAccount_shouldThrowInsufficientFunds_whenBalanceTooLow(){
        //ARRANGE
        Account account = new Account("Max Mustermann", 1000L);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));

        //ACT & ASSERT
        assertThrows(
                InsufficientFundsException.class,
                () -> accountService.debitAccount(1L,
                        new PaymentRequest(2500L, "Zu teuer"))
        );
    }
}
