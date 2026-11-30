package de.atruvia.paymentapi.repository;

import de.atruvia.paymentapi.domain.PaymentTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {
    Page<PaymentTransaction> findByAccountIdOrderByCreatedAtDesc
            (Long accountId, Pageable pageable);
}
