package ec.edu.ucuenca.mspasarelapagos.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "banner_financial_transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BannerFinancialTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String bannerId;

    @Column
    private Long transferNumber;

    @Column
    private String termCode;

    @Column
    private double amount;

    @Column
    private double balance;

    @Column
    private String descripción;

    @Column
    private LocalDateTime createdAt;

    @Column
    private LocalDateTime updatedAt;

    @Column
    private LocalDateTime maximumPaymentDate;

    @ManyToOne
    @JoinColumn(name = "detail_code", referencedColumnName = "code_transaction")
    private PaymentTransactionDetailsEntity paymentTransactionDetails;
}