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

    @Column
    private String codeCatalog;

    @Column
    private String description;

    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY)
    private List<PaymentTransactionDetailsEntity> paymentDetails = new ArrayList<>();
}
