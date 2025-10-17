package ec.edu.ucuenca.mspasarelapagos.model.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.OneToMany;
import jakarta.persistence.FetchType;
import jakarta.persistence.CascadeType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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

    @OneToMany(mappedBy = "transactionCodeCatalog", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @Builder.Default
    private List<PaymentTransactionDetailsEntity> paymentDetails = new ArrayList<>();

    // Método de conveniencia para manejar la relación bidireccional
    public void addPaymentDetail(PaymentTransactionDetailsEntity detail) {
        paymentDetails.add(detail);
        detail.setTransactionCodeCatalog(this);
    }
}
