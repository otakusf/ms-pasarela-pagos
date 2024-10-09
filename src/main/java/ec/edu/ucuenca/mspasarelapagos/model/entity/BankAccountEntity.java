package ec.edu.ucuenca.mspasarelapagos.model.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Comment;
import org.hibernate.envers.Audited;

import ec.edu.ucuenca.mspasarelapagos.model.enums.BankAccountType;
import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import lombok.Getter;
import lombok.Setter;


@Audited
@Getter
@Setter
@Entity
@Table(name = "bank_account")
public class BankAccountEntity extends Auditoria{
    @Comment("Bank Account ID")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idBankAccount;

    @Comment("Bank Account Number")
    @Column(unique = true)
    private String bankAccountNumber;

    @Comment("Bank Institution Name")
    @Column
    private String bankingInstitutionName;

    @Comment("Identification of the person owning the bank account")
    @Column
    private String identification;

    @Comment("Email of the person owning the bank account")
    @Column
    private String email;

    @Comment("Type of bank account")
    @Enumerated(EnumType.STRING)
    @Column
    private BankAccountType bankAccountType;

    @Comment("field to sees if the account has not been deleted logically ")
    @Column
    private Boolean active;

    @Comment("Name of the account holder")
    @Column
    private String accountHolder;
}
