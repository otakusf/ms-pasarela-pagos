package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentCouponDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentCouponEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PaymentCouponMapper {
    PaymentCouponEntity toEntity(PaymentCouponDto paymentCoupon);

    PaymentCouponDto entityTo(PaymentCouponEntity paymentCouponEntity);
}
