package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentCouponEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Class repository of payment coupon
 * 
 * @author mayra.llanos
 * @version 1.0
 */
public interface PaymentCouponRepository extends JpaRepository<PaymentCouponEntity, Long> {

    /**
     * Method to find a payment coupon by payment id
     * 
     * @param idPayment
     * @return PaymentCouponEntity
     */
    @Query(value = "SELECT * FROM Payment_Coupon WHERE payment_id = :idPayment and esta_activo='S'", nativeQuery = true)
    PaymentCouponEntity findPaymentCouponByIdPayment(@Param("idPayment") Long idPayment);

    @Query(value = "SELECT * FROM Payment_Coupon WHERE payment_id = :idPayment and coupon_id = :idCoupon", nativeQuery = true)
    PaymentCouponEntity findPaymentCouponByIdPaymentandIdCoupon(@Param("idPayment") Long idPayment,
            @Param("idCoupon") Long idCoupon);

}
