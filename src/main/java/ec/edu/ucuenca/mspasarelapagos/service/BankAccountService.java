package ec.edu.ucuenca.mspasarelapagos.service;


import ec.edu.ucuenca.mspasarelapagos.model.dto.CreateBankAccountDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.UpdateBankAccountDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BankAccountEntity;
import ec.edu.ucuenca.util.exception.UCuencaException;

import java.util.List;
import java.util.Optional;
/**
 * Class service to BankAccount
 * @author jonnathan.valdez
 * @version 1.0
 */
public interface BankAccountService {
    /**
     * Method to create a BankAccount
     * @param dto
     * @return BankAccountEntity
     * @throws UCuencaException
     */
    public BankAccountEntity createBankAccount(CreateBankAccountDTO dto) throws UCuencaException;
    /**
     * Method to update a BankAccount
     * @param id the ID of the BankAccount to update
     * @param dto the data transfer object containing the updated information
     * @return an Optional containing the updated BankAccountEntity if the update was successful, or an empty Optional if not
     */
    public Optional<BankAccountEntity> updateBankAccount(Long id, UpdateBankAccountDTO dto);

    /**
     * Method to delete a BankAccount
     * @param id the ID of the BankAccount to delete
     * @return an Optional containing the deleted BankAccountEntity if the deletion was successful, or an empty Optional if not
     */
    public Optional<BankAccountEntity> deleteBankAccount(Long id);

    /**
     * Method to get all active BankAccounts
     * @return List BankAccountEntity a list of active BankAccountEntity objects
     */
    public List<BankAccountEntity> getActiveBankAccounts();

}
