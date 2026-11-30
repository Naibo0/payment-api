package de.atruvia.paymentapi.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.LocalDateTime;

@Entity
@Table(name = "accounts")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(name = "owner_name", nullable = false)
    private String ownerName;

    @Column(name = "balance_cents", nullable = false)
    private Long balanceCents;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false,insertable = false)
    private LocalDateTime createdAt;

    protected Account(){
        //Pflicht-Konstruktor für JPA/Hibernate
    }

    public Account(String ownerName, Long balanceCents){
        this.ownerName = ownerName;
        this.balanceCents = balanceCents;
    }

    public Long getId(){
        return id;
    }

    public String getOwnerName(){
        return ownerName;
    }

    public Long getBalanceCents(){
        return balanceCents;
    }

    public void setBalanceCents(Long balanceCents){
        this.balanceCents = balanceCents;
    }

    public Long getVersion(){
        return version;
    }

    public LocalDateTime getCreatedAt(){
        return createdAt;
    }
}
