package org.glsid.creditrequestservice.mapper;

import org.glsid.creditrequestservice.dto.CreditRequestRequestDTO;
import org.glsid.creditrequestservice.dto.CreditRequestResponseDTO;
import org.glsid.creditrequestservice.entities.CreditRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * MapStruct mapper between credit request entities and API DTOs.
 */
@Mapper(componentModel = "spring")
public interface CreditRequestMapper {

    /**
     * Maps a {@link CreditRequest} entity to its response representation.
     *
     * @param creditRequest The entity to convert.
     * @return Corresponding response DTO.
     */
    @Mapping(target = "customer", ignore = true)
    CreditRequestResponseDTO fromCreditRequest(CreditRequest creditRequest);

    /**
     * Maps an incoming request payload to a {@link CreditRequest} entity.
     *
     * @param requestDTO The request payload to convert.
     * @return Corresponding entity.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "rejectionReason", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    CreditRequest toCreditRequest(CreditRequestRequestDTO requestDTO);
}
