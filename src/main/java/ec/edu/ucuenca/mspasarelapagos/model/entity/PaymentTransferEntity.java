package ec.edu.ucuenca.mspasarelapagos.model.entity;

import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Comment;
import org.hibernate.envers.Audited;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Class model object payment coupon entity
 * 
 * @author mayra.llanos
 * @version 1.0
 */

@Getter
@Setter
@Entity
@Table(name = "payment_transfer", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "payment_order_id" })
})
@Audited
public class PaymentTransferEntity extends Auditoria implements Serializable {
    /**
     * id payment coupon
     */
    @Comment("Payment-Transfer ID")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_payment_transfer")
    private Long idPaymentTransfer;

    /**
     * Related payment order entity
     */
    @Comment("Related payment order")
    @ManyToOne
    @NotNull
    @JoinColumn(name = "payment_order_id", referencedColumnName = "id_payment_order")
    private PaymentOrderEntity paymentOrder;

    /**
     * Account where the payment was made
     */
    @Comment("Account where the payment was made")
    @ManyToOne
    @NotNull
    @JoinColumn(name = "bank_account_id")
    private BankAccountEntity bank;

    /**
     * Used to describe the specific reason or purpose for making a payment
     */
    @Comment("Used to describe the specific reason or purpose for making a payment")
    @Column(name = "payment_reason")
    @NotNull
    private String paymentReason;

    @Comment("Used to identify the transfer with the bank")
    @Column(name = "reference_number")
    @NotNull
    private String referenceNumber;

    /**
     * date valid from coupon
     */
    @Comment("Date where transfer evidence was actually done")
    @Column(name = "transfer_date")
    @NotNull
    private LocalDateTime transferDate;

    /**
     * image id with proof of payment for transfers that are saved in alfresco
     */
    @Comment("Image ID with proof of payment for transfers that are saved in Alfresco")
    private String imageId;

    @Comment("Date where transfer evidence was uploaded")
    @Column(name = "upload_date")
    @NotNull
    private LocalDateTime uploadDate;
    /**
     * date valid from coupon
     */
    @Comment("Account from where the transfer comes from")
    @Column(name = "valid_from")
    @NotNull
    private String originAccountNumber;
    /**
     * date valid from coupon
     */
    @Comment("Holder of the account")
    @Column(name = "account_holder")
    @NotNull
    private String accountHolder;

}
