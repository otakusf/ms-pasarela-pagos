package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * Mapper for the entity Coupon and its DTO ApiResDto.
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CouponMapper {

    /**
     * Convert the DTO ApiResDto to the entity Coupon.
     * 
     * @param coupon the coupon entity to transform
     * @return couponEntity with the entity transformed
     */

    @Mapping(target = "origin", ignore = true)
    @Mapping(target = "estaActivo", ignore = true)
    @Mapping(target = "fechaActualizacion", ignore = true)
    @Mapping(target = "fechaCreacion", ignore = true)
    @Mapping(target = "usuarioActualizacion", ignore = true)
    @Mapping(target = "usuarioCreacion", ignore = true)
    CouponEntity toEntity(CouponDto coupon);

    /**
     * Convert the coupon entity to the DTO ApiResDto.
     * 
     * @param couponEntity the coupon entity to transform
     * @return coupondto with the DTO transformed
     */

    @Mapping(target = "idOrigin", source = "origin.idOrigin")
    CouponDto entityTo(CouponEntity couponEntity);

}
