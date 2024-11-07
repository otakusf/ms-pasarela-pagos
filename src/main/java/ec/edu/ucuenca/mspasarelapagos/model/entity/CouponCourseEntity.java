package ec.edu.ucuenca.mspasarelapagos.model.entity;

import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Comment;
import org.hibernate.envers.Audited;

import java.io.Serializable;

/**
 * Class model object coupon course entity
 * @author mayra.llanos
 * @version 1.0
 */
@Audited
@Getter
@Setter
@Entity
@Table(name = "coupon_course", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"coupon_id", "course_id"})
})
public class CouponCourseEntity extends Auditoria implements Serializable {
    /**
     * id coupon course
     */
    @Comment("Coupon Course ID")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_coupon_course")
    private Long idCouponCourse;

    /**
     * coupon in relation with course
     */
    @Comment("Coupon in relation with course")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn (name = "coupon_id", nullable = false)
    @NotNull
    private CouponEntity coupon;

    /**
     * id course of course in relation with coupon
     */
    @Comment("Course ID in relation with coupon")
    @NotNull
    @Column(name = "course_id", nullable = false)
    private Long courseId;

    /**
     * person limit of coupon by course
     */
    @Comment("Person limit of use coupon")
    @NotNull
    @Column(name = "person_limite")
    private Integer personLimit;
}
