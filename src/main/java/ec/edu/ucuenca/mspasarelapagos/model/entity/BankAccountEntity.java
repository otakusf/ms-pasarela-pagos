package ec.edu.ucuenca.mspasarelapagos.model.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import org.hibernate.annotations.Comment;
import org.hibernate.envers.Audited;

import ec.edu.ucuenca.mspasarelapagos.model.enums.BankAccountType;
import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Class model object bank account
 * 
 * @author jonnathan.valdez
 * @version 1.0
 */

@Getter
@Setter
@Entity
@Table(name = "bank_account")
@Audited
public class BankAccountEntity extends Auditoria {

    /**
     * Bank Account ID
     */
    @Comment("Bank Account ID")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idBankAccount;

    /**
     * Bank Account Number of the bank account
     */
    @Comment("Bank Account Number")
    @Column(unique = true)
    private String bankAccountNumber;

    /**
     * Bank institution name of the bank account
     */
    @Comment("Bank Institution Name")
    @Column
    private String bankingInstitutionName;

    /**
     * Identification of the person owning the bank account
     */
    @Comment("Identification of the person owning the bank account")
    @Column
    private String identification;

    /**
     * Email of the person owning the bank account
     */
    @Comment("Email of the person owning the bank account")
    @Column
    private String email;

    /**
     * Type of bank account
     */
    @Comment("Type of bank account")
    @Enumerated(EnumType.STRING)
    @Column
    private BankAccountType bankAccountType;

    /**
     * active id a status account
     */
    @Comment("field to sees if the account has not been deleted logically ")
    @Column
    private Boolean active;

    /**
     * Name of the account holder of bank account
     */
    @Comment("Name of the account holder")
    @Column
    private String accountHolder;
}
