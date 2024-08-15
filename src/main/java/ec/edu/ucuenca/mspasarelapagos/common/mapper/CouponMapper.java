package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.domain.Coupon;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CouponMapper {

    CouponEntity toEntity (Coupon coupon);

    Coupon entityTo (CouponEntity couponEntity);
}
