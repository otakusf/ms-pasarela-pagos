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
    private String description;

    @Column
    private LocalDateTime createdAt;

    @Column
    private LocalDateTime updatedAt;

    @Column
    private String receiptNumber;

    @Column(name = "tran_number_paid")
    private Long tranNumberPaid;

    @ManyToOne
    @JoinColumn(name = "payment_details_id")
    private PaymentTransactionDetailsEntity paymentTransactionDetails;
}