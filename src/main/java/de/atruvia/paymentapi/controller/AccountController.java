package de.atruvia.paymentapi.controller;

import de.atruvia.paymentapi.domain.Account;
import de.atruvia.paymentapi.dto.AccountResponse;
import de.atruvia.paymentapi.dto.CreateAccountRequest;
import de.atruvia.paymentapi.dto.PaymentRequest;
import de.atruvia.paymentapi.dto.PaymentResponse;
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
}
