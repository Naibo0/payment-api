package de.atruvia.paymentapi.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment_transactions")
public class PaymentTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_id", nullable = false)
    private Long accountId;

    @Column(name = "amountCents", nullable = false)
    private Long amountCents;

    @Column(name = "reference")
    private String reference;

    @Column(name = "created_at", nullable = false, updatable = false, insertable = false)
    private LocalDateTime createdAt;

    protected PaymentTransaction(){
    }

    public PaymentTransaction(Long accountId, Long amountCents, String reference){
        this.accountId = accountId;
        this.amountCents = amountCents;
        this.reference = reference;
    }

    public Long getId(){
        return id;
    }

    public Long getAccountId(){
        return accountId;
    }

    public Long getAmountCents(){
        return  amountCents;
    }

    public String getReference(){
        return reference;
    }

    public LocalDateTime getCreatedAt(){
        return createdAt;
    }
}
