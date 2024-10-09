package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CouponMapper {

    CouponEntity toEntity (CouponDto coupon);

    CouponDto entityTo (CouponEntity couponEntity);
}
