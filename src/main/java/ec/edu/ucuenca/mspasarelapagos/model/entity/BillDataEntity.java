package ec.edu.ucuenca.mspasarelapagos.model.entity;

import java.io.Serializable;
import java.util.Set;

import org.hibernate.annotations.Comment;
import org.hibernate.annotations.Where;
import org.hibernate.envers.Audited;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import ec.edu.ucuenca.mspasarelapagos.model.enums.BillIssuer;
import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Class model object bill data entity
 * 
 * @author mayra.llanos
 * @version 1.0
 */

@Setter
@Getter
@Entity
@Table(name = "bill_data")
@NoArgsConstructor
@AllArgsConstructor
@Audited
public class BillDataEntity extends Auditoria implements Serializable {
    /**
     * id bill data
     */
    @Comment("Bill Data ID")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_bill_data")
    private Long idBillData;
    /**
     * id of the type of identification document
     */
    @Comment("Id of the type of identification document")
    @Column(name = "identification_type_id")
    @NotNull
    private Long identificationTypeId;
    /**
     * number of the identification document
     */
    @Comment("Number of Identifier document")
    @Column(name = "identifier_document")
    @NotNull
    private String identifierDocument;
    /**
     * first name of the client
     */
    @Comment("First name of the client")
    @Column(name = "first_name")
    @NotNull
    private String firstName;
    /**
     * second name of the client
     */
    @Comment("Second name of the client")
    @Column(name = "second_name")
    private String secondName;
    /**
     * last name of the client
     */
    @Comment("Last name of the client")
    @Column(name = "Last_name")
    @NotNull
    private String LastName;
    /**
     * second last name of the client
     */
    @Comment("Address of the client")
    @Column(name = "address")
    @NotNull
    private String address;
    /**
     * phone number of the client
     */
    @Comment("Phone number of the client")
    @Column(name = "phone_number")
    @NotNull
    private String phoneNumber;
    /**
     * email of the client
     */
    @Comment("Email of the client")
    @Column(name = "email")
    @NotNull
    private String email;
    /**
     * payment related with bill data
     */
    @OneToOne
    @JoinColumn(name = "id_payment_order", nullable = false, unique = true)
    @Comment("Order Payment ID for bill data")
    private PaymentOrderEntity paymentOrder;

    @Enumerated(EnumType.STRING)
    @Comment("Indicates the source of the bill, either from a banner transaction or the payment gateway.")
    private BillIssuer issuer;

    @Comment("List of payments coupon associated with this payment")
    @Where(clause = "esta_activo = 'S'")
    @OneToMany(mappedBy = "billData", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference
    private Set<BannerRecordsEntity> bannerRecord;

}
