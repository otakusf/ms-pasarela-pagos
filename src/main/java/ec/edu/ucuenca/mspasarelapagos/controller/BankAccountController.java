package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.common.mapper.BankAccountMapper;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CreateBankAccountDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.UpdateBankAccountDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BankAccountEntity;
import ec.edu.ucuenca.mspasarelapagos.service.BankAccountService;
import ec.edu.ucuenca.util.exception.UCuencaException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Class payment controller by different process crud by payment
 * 
 * @author jonnathan.valdez
 * @version 1.0.0
 */
@RestController
@RequestMapping("/bank-accounts")
@RequiredArgsConstructor
public class BankAccountController {

    private final BankAccountService bankAccountService;
    private final BankAccountMapper bankAccountMapper;

    /**
     * Method that creates a bank account
     * 
     * @param dto, object bank account
     * @return bank account
     * @throws UCuencaException
     */
    @PostMapping
    public ResponseEntity<CreateBankAccountDTO> createBankAccount(
            @Valid @RequestBody CreateBankAccountDTO dto) throws UCuencaException {
        BankAccountEntity createdAccount = bankAccountService.createBankAccount(dto);
        return new ResponseEntity<>(bankAccountMapper.entityTo(createdAccount), HttpStatus.CREATED);
    }

    /**
     * Method that updates a bank account
     * 
     * @param id
     * @param dto
     * @return bank account
     */
    @PutMapping("/{id}")
    public ResponseEntity<CreateBankAccountDTO> updateBankAccount(
            @Valid @PathVariable Long id,
            @RequestBody UpdateBankAccountDTO dto) {
        return bankAccountService.updateBankAccount(id, dto)
                .map(updatedAccount -> new ResponseEntity<>(bankAccountMapper.entityTo(updatedAccount), HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    /**
     * Method that deletes a bank account
     * 
     * @param id
     * @return
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<CreateBankAccountDTO> deleteBankAccount(@PathVariable Long id) {
        return bankAccountService.deleteBankAccount(id)
                .map(deletedAccount -> new ResponseEntity<>(bankAccountMapper.entityTo(deletedAccount), HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    /**
     * Method that gets all active bank accounts
     * 
     * @return list of bank accounts active
     */
    @GetMapping
    public ResponseEntity<List<CreateBankAccountDTO>> getActiveBankAccounts() {
        List<BankAccountEntity> activeAccounts = bankAccountService.getActiveBankAccounts();
        return new ResponseEntity<>(bankAccountMapper.entityTo(activeAccounts), HttpStatus.OK);
    }
}
