package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CreateBankAccountDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BankAccountEntity;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface BankAccountMapper {
    BankAccountEntity toEntity(CreateBankAccountDTO bankAccount);
    CreateBankAccountDTO entityTo(BankAccountEntity bankAccountEntity);
    List<CreateBankAccountDTO> entityTo(List<BankAccountEntity> bankAccountEntity);
    List<BankAccountEntity> toEntity(List<CreateBankAccountDTO> bankAccount);
}
