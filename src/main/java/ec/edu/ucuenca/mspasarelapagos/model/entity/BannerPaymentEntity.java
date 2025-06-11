package ec.edu.ucuenca.mspasarelapagos.model.entity;

import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import org.hibernate.annotations.Comment;

/**
 * Entity representing a payment banner associated with student debts.
 */
//@Entity
//@Table(name = "banner_payment")
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//public class BannerPaymentEntity {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    @Column(name = "id", nullable = false)
//    @Comment("Auto-generated primary key")
//    private Long id;
//
//    @Column(name = "banner_id", nullable = false)
//    @Comment("Unique identifier for the banner")
//    private String bannerId;
//
//    @Column(name = "term_code", nullable = false)
//    @Comment("Academic term code (semester or period)")
//    private String termCode;
//
//    @Column(name = "debt_concept")
//    @Comment("Description or code of the debt concept")
//    private String debtConcept;
//
//    @Column(name = "amount_to_pay")
//    @Comment("Amount to be paid for the debt")
//    private Double amountToPay;
//
//    @Column(name = "due_date")
//    @Comment("Due date for the payment")
//    private String dueDate;
//
//    @Column(name = "discount_amount")
//    @Comment("Discount amount applied, if any")
//    private Double discountAmount;
//
//    @Column(name = "discount_concept")
//    @Comment("Description or code of the discount concept")
//    private String discountConcept;
//}

