package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponCourseEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CouponCourseMapper {

    CouponCourseEntity toEntity(CouponCourseDto couponCourse);

    CouponCourseDto entityTo(CouponCourseEntity couponCourseEntity);
}
