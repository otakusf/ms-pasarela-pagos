package ec.edu.ucuenca.mspasarelapagos.service;


import ec.edu.ucuenca.mspasarelapagos.model.dto.CreateBankAccountDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.UpdateBankAccountDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BankAccountEntity;
import ec.edu.ucuenca.util.exception.UCuencaException;

import java.util.List;
import java.util.Optional;

public interface BankAccountService {

    public BankAccountEntity createBankAccount(CreateBankAccountDTO dto) throws UCuencaException;
    public Optional<BankAccountEntity> updateBankAccount(Long id, UpdateBankAccountDTO dto);
    public Optional<BankAccountEntity> deleteBankAccount(Long id);
    public List<BankAccountEntity> getActiveBankAccounts();

}
