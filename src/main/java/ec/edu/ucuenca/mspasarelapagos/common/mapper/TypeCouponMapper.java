package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.TypeCouponDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.TypeCouponEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
/**
 * Mapper for the entity Type Coupon and its DTO ApiResDto.
 * @author mayra.llanos
 * @version 1.0
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface TypeCouponMapper {

    /**
     * Convert the DTO TypeCouponDto to the entity TypeCouponEntity.
     * @param coupon the type coupon  dto to transform
     * @return type coupon entity with the entity transformed
     */
    TypeCouponEntity toEntity (TypeCouponDto coupon);

    /**
     * Convert the entity TypeCouponEntity to the DTO TypeCouponDto.
     * @param couponEntity the type coupon entity to transform
     * @return TypeCouponDto with the dto transformed
     */
    TypeCouponDto entityTo (TypeCouponEntity couponEntity);

}
