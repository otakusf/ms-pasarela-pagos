package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CreateBankAccountDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.UpdateBankAccountDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BankAccountEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.BankAccountRepository;
import ec.edu.ucuenca.mspasarelapagos.service.BankAccountService;
import ec.edu.ucuenca.util.exception.UCuencaException;
import lombok.RequiredArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.springframework.stereotype.Service;

/**
 * Class service implement for bank account
 * 
 * @author jonnathan.valdez
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
public class BankAccountServiceImpl implements BankAccountService {
    private final BankAccountRepository bankAccountRepository;

    /**
     * Method create new Bank Account
     * 
     * @param dto
     * @return bank account entity
     * @throws UCuencaException
     */
    public BankAccountEntity createBankAccount(CreateBankAccountDTO dto) throws UCuencaException {
        DatosSession datosSession = new DatosSession();
        BankAccountEntity newAccount = new BankAccountEntity();
        newAccount.setBankAccountNumber(dto.getBankAccountNumber());
        newAccount.setBankingInstitutionName(dto.getBankingInstitutionName());
        newAccount.setIdentification(dto.getIdentification());
        newAccount.setEmail(dto.getEmail());
        newAccount.setAccountHolder(dto.getAccountHolder());
        newAccount.setBankAccountType(dto.getBankAccountType());
        newAccount.setFechaCreacion(new Date());
        newAccount.setUsuarioCreacion(datosSession.recuperaUsuario());
        newAccount.setActive(true);
        return bankAccountRepository.save(newAccount);
    }

    /**
     * Method update Bank Account
     * 
     * @param id
     * @param dto update bank account
     * @return BankAccountEntity
     */
    public Optional<BankAccountEntity> updateBankAccount(Long id, UpdateBankAccountDTO dto) {
        return bankAccountRepository.findById(id)
                .map(existingAccount -> {
                    updateIfNotNull(dto::getBankAccountNumber, existingAccount::setBankAccountNumber);
                    updateIfNotNull(dto::getBankingInstitutionName, existingAccount::setBankingInstitutionName);
                    updateIfNotNull(dto::getIdentification, existingAccount::setIdentification);
                    updateIfNotNull(dto::getEmail, existingAccount::setEmail);
                    updateIfNotNull(dto::getBankAccountType, existingAccount::setBankAccountType);
                    updateIfNotNull(dto::getAccountHolder, existingAccount::setAccountHolder);
                    return bankAccountRepository.save(existingAccount);
                });
    }

    /**
     * Method logical remove Bank Account
     * 
     * @param id
     * @return BankAccountEntity
     */
    public Optional<BankAccountEntity> deleteBankAccount(Long id) {
        return bankAccountRepository.findById(id)
                .map(existingAccount -> {
                    existingAccount.setActive(false);
                    return bankAccountRepository.save(existingAccount);
                });
    }

    /**
     * Method return list all Bank Account active that not logical remove
     * 
     * @return List BankAccountEntity
     */
    // Listar todas las cuentas bancarias que no han sido eliminadas lógicamente
    public List<BankAccountEntity> getActiveBankAccounts() {
        return bankAccountRepository.findByActiveTrue();
    }

    /**
     * Method that return object dependent of if this not null
     * 
     * @param getter
     * @param setter
     * @param <T>
     */
    private <T> void updateIfNotNull(Supplier<T> getter, Consumer<T> setter) {
        T value = getter.get();
        if (value != null) {
            setter.accept(value);
        }
    }
}
