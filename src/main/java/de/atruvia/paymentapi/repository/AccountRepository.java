package de.atruvia.paymentapi.repository;

import de.atruvia.paymentapi.domain.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {
}
