package ec.edu.ucuenca.mspasarelapagos.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "payment_transaction_details")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentTransactionDetailsEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code_transaction", unique = true)
    private String codeTransaction;

    @Column
    private String description;

    @Column
    private String transactionType;

    @Column
    private String transactionPriority;

    @OneToMany(mappedBy = "paymentTransactionDetails")
    private Set<BannerFinancialTransaction> bannerFinancialTransactions = new HashSet<>();

    @ManyToOne
    @JoinColumn(
            name = "catalog_code", // Columna en esta tabla
            referencedColumnName = "codeCatalog", // Columna en TransactionCodeCatalog
            insertable = false, updatable = false
    )
    private TransactionCodeCatalog category;
}
