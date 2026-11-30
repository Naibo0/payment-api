package de.atruvia.paymentapi.controller;

import de.atruvia.paymentapi.dto.*;
import de.atruvia.paymentapi.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {
    private final AccountService accountService;

    public AccountController(AccountService accountService){
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody CreateAccountRequest request){
        AccountResponse created = accountService.createAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable Long id){
        AccountResponse account = accountService.getAccountByID(id);
        return ResponseEntity.ok(account);
    }

    @PostMapping("/{id}/payments")
    public ResponseEntity<PaymentResponse> createPayment(
            @PathVariable Long id,
            @Valid @RequestBody PaymentRequest request){
        PaymentResponse response = accountService.debitAccount(id, request);
        return  ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/transactions")
    public ResponseEntity<Page<TransactionResponse>> getAccountTransactions(
            @PathVariable Long id,
            @PageableDefault Pageable pageable){
        return ResponseEntity.ok(accountService.getTransactionsForAccount(id, pageable));
    }
}
