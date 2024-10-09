package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentCouponEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PaymentCouponRepository extends JpaRepository<PaymentCouponEntity,Long> {

    @Query(value = "SELECT * FROM Payment_Coupon WHERE payment_id = :idPayment and esta_activo='S'",
            nativeQuery = true)
    List<PaymentCouponEntity> listAllPaymentsCouponsByPaymentId(@Param("idPayment") Long idPayment);

    @Query(value = "SELECT * FROM Payment_Coupon WHERE payment_id = :idPayment and coupon_id = :idCoupon and esta_activo='S'",
            nativeQuery = true)
    PaymentCouponEntity findPaymentCouponByIds(@Param("idPayment") Long idPayment,@Param("idCoupon") Long idCoupon);
}
