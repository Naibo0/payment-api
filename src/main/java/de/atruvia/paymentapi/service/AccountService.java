package de.atruvia.paymentapi.service;

import de.atruvia.paymentapi.domain.Account;
import de.atruvia.paymentapi.domain.PaymentTransaction;
import de.atruvia.paymentapi.dto.AccountResponse;
import de.atruvia.paymentapi.dto.CreateAccountRequest;
import de.atruvia.paymentapi.dto.PaymentResponse;
import de.atruvia.paymentapi.dto.PaymentRequest;
import de.atruvia.paymentapi.dto.TransactionResponse;
import de.atruvia.paymentapi.exception.AccountNotFoundException;
import de.atruvia.paymentapi.exception.InsufficientFundsException;
import de.atruvia.paymentapi.repository.AccountRepository;
import de.atruvia.paymentapi.repository.PaymentTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    private final PaymentTransactionRepository paymentTransactionRepository;

    public AccountService(AccountRepository accountRepository, PaymentTransactionRepository paymentTransactionRepository){
        this.accountRepository = accountRepository;
        this.paymentTransactionRepository = paymentTransactionRepository;
    }

    @Transactional
    public AccountResponse createAccount(CreateAccountRequest request){
        Account account = new Account(request.ownerName(), request.initialBalanceCents());
        Account saved = accountRepository.save(account);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccountByID(Long id){
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
        return toResponse(account);
    }

    private AccountResponse toResponse(Account account){
        return new AccountResponse(
                account.getId(),
                account.getOwnerName(),
                account.getBalanceCents(),
                account.getCreatedAt()
        );
    }

    @Transactional
    public PaymentResponse debitAccount(Long accountId, PaymentRequest request){
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        if(account.getBalanceCents() < request.amountCents()){
            throw new InsufficientFundsException(accountId, account.getBalanceCents(), request.amountCents());
        }

        account.setBalanceCents(account.getBalanceCents() - request.amountCents());

        PaymentTransaction tx = new PaymentTransaction(
                account.getId(),
                -request.amountCents(),
                request.reference()
        );
        PaymentTransaction savedTx = paymentTransactionRepository.save(tx);

        return new PaymentResponse(
                savedTx.getId(),
                account.getId(),
                savedTx.getAmountCents(),
                savedTx.getReference(),
                account.getBalanceCents()
                );
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getTransactionsForAccount(Long accountId, Pageable pageable){
        if(!accountRepository.existsById(accountId)){
            throw new AccountNotFoundException(accountId);
        }
        return paymentTransactionRepository.findByAccountIdOrderByCreatedAtDesc(accountId, pageable)
                .map(tx -> new TransactionResponse(
                        tx.getId(),
                        tx.getAccountId(),
                        tx.getAmountCents(),
                        tx.getReference(),
                        tx.getCreatedAt()
                ));
    }
}
