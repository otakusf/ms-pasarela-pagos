package ec.edu.ucuenca.mspasarelapagos.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.OneToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.FetchType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.JoinColumn;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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

    @OneToMany(mappedBy = "paymentTransactionDetails", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<BannerFinancialTransaction> bannerFinancialTransactions = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_code_catalog_id")
    @JsonIgnore
    private TransactionCodeCatalog transactionCodeCatalog;
}
