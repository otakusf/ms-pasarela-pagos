package ec.edu.ucuenca.mspasarelapagos.common.mapper;


import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseListDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponCourseEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CouponCourseMapper {
    /*
    CouponMapper INSTANCE = Mappers.getMapper(CouponMapper.class);

    @Mapping(source = "idCouponCourse", target = "idCouponCourse")
    @Mapping(source = "coupon", target = "coupon")
    @Mapping(source = "courseId", target = "courseId")

    CouponCourseDto couponEntityToCouponCourseDto(CouponEntity couponEntity);*/

    CouponCourseEntity toEntity(CouponCourseDto couponCourse);

    CouponCourseDto entityTo(CouponCourseEntity couponCourseEntity);

    @Mapping(source = "idCouponCourse", target = "idCouponCourse")
    @Mapping(source = "coupon.idCoupon", target = "couponId")
    @Mapping(source = "courseId", target = "courseId")
    @Mapping(source = "personLimit", target = "personLimit")
    CouponCourseListDto entityCourseTo(CouponCourseEntity couponCourseEntity);
}

