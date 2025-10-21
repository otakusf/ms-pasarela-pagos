package ec.edu.ucuenca.mspasarelapagos.model.entity;


import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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