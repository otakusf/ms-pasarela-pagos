package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseListDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponCourseEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * Mapper for the entity coupon course and its DTO ApiResDto.
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = {
        CouponMapper.class,
        ProductVirtualKeyMapper.class
})
public interface CouponCourseMapper {

    @Mapping(target = "productId", ignore = true)
    @Mapping(target = "estaActivo", ignore = true)
    @Mapping(target = "fechaActualizacion", ignore = true)
    @Mapping(target = "fechaCreacion", ignore = true)
    @Mapping(target = "usuarioActualizacion", ignore = true)
    @Mapping(target = "usuarioCreacion", ignore = true)
    CouponCourseEntity toEntity(CouponCourseDto couponCourse);

    @Mapping(source = "productId.keyBody", target = "product")
    CouponCourseDto entityTo(CouponCourseEntity couponCourseEntity);

    /**
     * Convert an entity coupon course to coupon course dto.
     * 
     * @param couponCourseEntity the coupon course entity
     * @return CouponCourseListDto with coupon course dto
     */
    @Mapping(source = "idCouponCourse", target = "idCouponCourse")
    @Mapping(source = "coupon.idCoupon", target = "couponId")
    @Mapping(source = "personLimit", target = "personLimit")
    @Mapping(target = "couponUsed", ignore = true)
    @Mapping(source = "productId.keyBody", target = "product")
    CouponCourseListDto entityCourseTo(CouponCourseEntity couponCourseEntity);
}
