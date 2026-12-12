package org.glsid.accountservice.repository;

import org.glsid.accountservice.entities.AccountOperation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA Repository interface for {@link AccountOperation} ledger records.
 */
@Repository
public interface AccountOperationRepository extends JpaRepository<AccountOperation, Long> {

    /**
     * Retrieves all operations associated with a specific bank account.
     *
     * @param bankAccountId Unique identifier of the bank account.
     * @return List of matching ledger operations.
     */
    List<AccountOperation> findByBankAccountId(String bankAccountId);
}