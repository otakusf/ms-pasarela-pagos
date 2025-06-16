package ec.edu.ucuenca.mspasarelapagos.model.entity;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.Comment; // Hibernate's @Comment annotation
import org.hibernate.envers.Audited;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entity representing a student registration in the system.
 * Maps to the database table storing student registration information.
 */
@Getter
@Setter
@Entity
@Table(name = "student_registration") // Explicit table name (optional)
@Audited
public class StudentRegistrationEntity {

    @Id
    @Column(name = "user_id", nullable = false, unique = true)
    @Comment("Unique identifier for the student/user (Primary Key)")
    private String userid;

    @Column(name = "branch_code", length = 20)
    @Comment("Code representing the branch/institution where the student is registered")
    private String branchcode;

    @Column(name = "first_name", length = 100)
    @Comment("Student's first name")
    private String firstname;

    @Column(name = "category_code", length = 20)
    @Comment("Category code representing student type (e.g., undergraduate, graduate)")
    private String categorycode;

    @Column(name = "date_expiry")
    @Comment("Expiration date of the student's registration/membership (format: YYYY-MM-DD)")
    private String dateexpiry;

    @Column(length = 20)
    @Comment("Student's mobile phone number")
    private String mobile;

    @Column(name = "date_of_birth")
    @Comment("Student's date of birth (format: YYYY-MM-DD)")
    private String dateOfBirth;

    @Column(name = "address_line2")
    @Comment("Secondary address line (optional)")
    private String B_address2;

    @Column(name = "borrower_notes", columnDefinition = "TEXT")
    @Comment("Additional notes/comments about the student")
    private String borrowernotes;

    @Column(name = "professional_email", length = 100)
    @Comment("Professional email address (alternative to primary email)")
    private String emailpro;

    @Column(length = 100)
    @Comment("Student's last name/family name")
    private String surname;

    @Column(name = "card_number", length = 50)
    @Comment("Identification/library card number")
    private String cardnumber;

    @Column(name = "address_line1")
    @Comment("Primary address line")
    private String B_address;

    @Column(length = 100)
    @Comment("Primary email address")
    private String email;
}
