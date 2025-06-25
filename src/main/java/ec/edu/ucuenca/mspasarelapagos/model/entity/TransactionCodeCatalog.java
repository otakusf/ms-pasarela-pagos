package ec.edu.ucuenca.mspasarelapagos.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "transaction_code_catalog")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionCodeCatalog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "catalog_code")
    private String catalogCode;

    @Column
    private String description;

    // Relación inversa (bidireccional)
    @OneToMany(mappedBy = "transactionCodeCatalog", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<PaymentTransactionDetailsEntity> paymentDetails = new ArrayList<>();

    // Método de conveniencia para manejar la relación bidireccional
    public void addPaymentDetail(PaymentTransactionDetailsEntity detail) {
        paymentDetails.add(detail);
        detail.setTransactionCodeCatalog(this);
    }
}
