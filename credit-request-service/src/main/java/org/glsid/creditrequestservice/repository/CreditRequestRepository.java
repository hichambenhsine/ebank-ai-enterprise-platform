package org.glsid.creditrequestservice.repository;

import org.glsid.creditrequestservice.entities.CreditRequest;
import org.glsid.creditrequestservice.enums.CreditStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for {@link CreditRequest} persistence.
 */
@Repository
public interface CreditRequestRepository extends JpaRepository<CreditRequest, String> {

    List<CreditRequest> findByCustomerId(Long customerId);

    List<CreditRequest> findByStatus(CreditStatus status);
}
