package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.domain.PaymentCoupon;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentCouponEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PaymentCouponMapper {
    PaymentCouponEntity toEntity(PaymentCoupon paymentCoupon);

    PaymentCoupon entityTo(PaymentCouponEntity paymentCouponEntity);
}
