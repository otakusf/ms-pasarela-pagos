package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import ec.edu.ucuenca.mspasarelapagos.model.dto.EnrollmentBannerDto;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.dto.ComEnrollmentBannerDto;

/**
 * Mapper for the entity Enrollment and its DTO ApiResDto.
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface EnrollmentMapper {

    /**
     * Convert the DTO ApiResDto to the entity Enrollment.
     * 
     * @param apiRes the apiRes entity to transform
     * @return enrollment with the entity transformed
     */
    ComEnrollmentBannerDto modelToCom(EnrollmentBannerDto apiRes);
}
