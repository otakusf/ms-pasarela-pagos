package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.domain.CouponCourse;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponCourseEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CouponCourseMapper {

    CouponCourseEntity toEntity(CouponCourse couponCourse);

    CouponCourse entityTo(CouponCourseEntity couponCourseEntity);
}
