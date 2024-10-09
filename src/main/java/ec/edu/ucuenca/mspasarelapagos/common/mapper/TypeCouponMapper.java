package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.TypeCouponDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.TypeCouponEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface TypeCouponMapper {

    TypeCouponEntity toEntity (TypeCouponDto coupon);

    TypeCouponDto entityTo (TypeCouponEntity couponEntity);

}
