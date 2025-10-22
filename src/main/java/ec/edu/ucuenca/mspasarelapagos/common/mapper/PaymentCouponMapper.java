package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentCouponDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentCouponEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * Mapper for the entity Payment Coupon and its DTO ApiResDto.
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = {
        PaymentMapper.class,
        ProductVirtualKeyMapper.class
})
public interface PaymentCouponMapper {
    /**
     * Convert payment coupon dto to entity
     * 
     * @param paymentCoupon payment coupon dto
     * @return payment coupon entity converted
     */
    PaymentCouponEntity toEntity(PaymentCouponDto paymentCoupon);

    /**
     * Convert payment coupon entity to dto
     * 
     * @param paymentCouponEntity payment coupon entity
     * @return payment coupon dto converted
     */
    @Mapping(target = "payment.product", source = "payment.product.keyBody")
    PaymentCouponDto entityTo(PaymentCouponEntity paymentCouponEntity);

}
