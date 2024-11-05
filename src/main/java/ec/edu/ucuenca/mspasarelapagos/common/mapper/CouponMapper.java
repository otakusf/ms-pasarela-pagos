package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * Mapper for the entity Coupon and its DTO ApiResDto.
 * @author mayra.llanos
 * @version 1.0
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CouponMapper {

    /**
     * Convert the DTO ApiResDto to the entity Coupon.
     * @param coupon the coupon entity to transform
     * @return couponEntity with the entity transformed
     */
    CouponEntity toEntity (CouponDto coupon);

    /**
     * Convert the coupon entity to the DTO ApiResDto.
     * @param couponEntity the coupon entity to transform
     * @return coupondto with the DTO transformed
     */
    CouponDto entityTo (CouponEntity couponEntity);
}
