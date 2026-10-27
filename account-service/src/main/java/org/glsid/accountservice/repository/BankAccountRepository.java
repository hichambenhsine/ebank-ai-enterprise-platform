package org.glsid.accountservice.repository;

import org.glsid.accountservice.entities.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA Repository interface for {@link BankAccount} entity persistence.
 */
@Repository
public interface BankAccountRepository extends JpaRepository<BankAccount, String> {
}
