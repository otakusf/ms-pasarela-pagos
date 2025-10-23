package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CreateBankAccountDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BankAccountEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * Mapper for the entity Alumni and its DTO ApiResDto.
 * 
 * @author jonnathan.valdez
 * @version 1.0
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface BankAccountMapper {
    /**
     * Convert an ApiResDto to an entity bank account.
     * 
     * @param bankAccount the dto bank account
     * @return BankAccountEntity with bank account entity
     */
    // @Mapping(target = "active", ignore = true)
    @Mapping(target = "estaActivo", ignore = true)
    @Mapping(target = "fechaActualizacion", ignore = true)
    @Mapping(target = "fechaCreacion", ignore = true)
    @Mapping(target = "usuarioActualizacion", ignore = true)
    @Mapping(target = "usuarioCreacion", ignore = true)
    BankAccountEntity toEntity(CreateBankAccountDTO bankAccount);

    /**
     * Convert an entity bank account to bank account dto.
     * 
     * @param bankAccountEntity the bank account entity
     * @return CreateBankAccountDTO with bank account dto
     */
    CreateBankAccountDTO entityTo(BankAccountEntity bankAccountEntity);

    /**
     * Convert list object create bank account entity to list bank account dto.
     * 
     * @param bankAccountEntity the list bank account entity
     * @return List<CreateBankAccountDTO> with list bank account dto
     */
    List<CreateBankAccountDTO> entityTo(List<BankAccountEntity> bankAccountEntity);

    /**
     * Convert list object create dto to list bank account entity.
     * 
     * @param bankAccount the list bank account dto
     * @return List<BankAccountEntity> with list bank account entity
     */
    List<BankAccountEntity> toEntity(List<CreateBankAccountDTO> bankAccount);
}
