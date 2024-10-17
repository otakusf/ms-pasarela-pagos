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
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Comment;
import org.hibernate.envers.Audited;

import java.io.Serializable;

@Audited
@Setter
@Getter
@Entity
@Table(name = "invoice_data")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceDataEntity extends Auditoria implements Serializable {
    @Comment("Invoice Data ID")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_invoice_data")
    private Long idInvoiceData;
    @Comment("Id of the type of identification document")
    @Column(name = "identification_type_id")
    @NotNull
    private Long identificationTypeId;
    @Comment("Number of Identifier document")
    @Column(name = "identifier_document")
    @NotNull
    private String identifierDocument;
    @Comment("First name of the client")
    @Column(name = "first_name")
    @NotNull
    private String firstName;
    @Comment("Second name of the client")
    @Column(name = "second_name")
    private String secondName;
    @Comment("Last name of the client")
    @Column(name = "Last_name")
    @NotNull
    private String LastName;
    @Comment("Address of the client")
    @Column(name = "address")
    @NotNull
    private String address;
    @Comment("Phone number of the client")
    @Column(name = "phone_number")
    @NotNull
    private String phoneNumber;
    @Comment("Email of the client")
    @Column(name = "email")
    @NotNull
    private String email;
    @Comment("Payment id for invoice data")
    @ManyToOne
    @JoinColumn(name = "payment_id")
    private PaymentEntity paymentEntity;
}
