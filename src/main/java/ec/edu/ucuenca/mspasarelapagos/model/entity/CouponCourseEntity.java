package ec.edu.ucuenca.mspasarelapagos.model.entity;

import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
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
 * 
 * @author mayra.llanos
 * @version 1.0
 */

@Getter
@Setter
@Entity
@Table(name = "coupon_course", uniqueConstraints = {
                @UniqueConstraint(columnNames = { "coupon_id", "product_id" })
}, indexes = {
                @Index(name = "idx_coupon_course_product_auto_activo", columnList = "product_id, auto_apply, esta_activo")
})
@Audited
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
         * coupon related with course
         */
        @Comment("Coupon related with product")
        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "coupon_id", nullable = false)
        @NotNull
        private CouponEntity coupon;

        /**
         * id course of course related with coupon
         */
        @Comment("Course ID related with coupon")
        @NotNull
        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "product_id", nullable = false, foreignKey = @ForeignKey(name = "fk_virtual_key"))
        private ProductVirtualKeyEntity productId;
        // private String productId;

        /**
         * person limit of coupon by course
         */
        @Comment("Person limit of use coupon")
        @NotNull
        @Column(name = "person_limite")
        private Integer personLimit;

        @Comment("Flag to autoapply coupons on new payments")
        @Column(name = "auto_apply")
        private Boolean autoApply;
}
