package de.atruvia.paymentapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.atruvia.paymentapi.dto.AccountResponse;
import de.atruvia.paymentapi.dto.CreateAccountRequest;
import de.atruvia.paymentapi.dto.PaymentRequest;
import de.atruvia.paymentapi.exception.InsufficientFundsException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

@SpringBootTest
public class PaymentConcurrencyIntegrationTest {

    @Autowired
    private AccountService accountService;

    @Test
    void concurrentDebits_shouldNeverOverdrawAccount() throws Exception{
        //ARRANGE: Konto mit 10.000 Cent anlegen
        AccountResponse created = accountService.createAccount(
                new CreateAccountRequest("Concurrency Tester", 10000L)
        );

        CountDownLatch startGun = new CountDownLatch(1);
        List<Throwable> errors = Collections.synchronizedList(new ArrayList<>());

        Runnable debitTask = () -> {
            try{
                startGun.await(); //Beide Threads warten auf das gemeinsame Startsignal
                accountService.debitAccount(created.id(), new PaymentRequest
                        (8000L, "Parallele Abbuchung"));
            } catch (Throwable t){
                errors.add(t);
            }
        };

        //ACT: Beide Threads gleichzeitig loslaufen lassen
        try(ExecutorService pool = Executors.newFixedThreadPool(2)){
            Future<?> f1 = pool.submit(debitTask);
            Future<?> f2 = pool.submit(debitTask);
            startGun.countDown();
            f1.get();
            f2.get();
        }

        //ASSERT: Genau 1 Fehler(Optimistic Lock oder zu wenig Guthaben) & Rest Guthaben = 2.000 Cent
        assertEquals(1, errors.size());
        Throwable error = errors.getFirst();
        assertTrue(
                error instanceof ObjectOptimisticLockingFailureException
                || error instanceof InsufficientFundsException,
                "Unerwarteter Fehlertyp: " + error
        );

        AccountResponse finalAccount = accountService.getAccountByID(created.id());
        assertEquals(2000L, finalAccount.balanceCents());
    }
}
