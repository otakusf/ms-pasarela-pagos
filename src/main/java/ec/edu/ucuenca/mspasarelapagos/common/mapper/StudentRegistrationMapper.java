package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.entity.StudentRegistrationEntity;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.dto.StudentRegistrationDTO;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * Mapper for the entity Payment Coupon and its DTO ApiResDto.
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface StudentRegistrationMapper {
    /**
     * Convert payment coupon dto to entity
     * 
     * @param paymentCoupon payment coupon dto
     * @return payment coupon entity converted
     */
    StudentRegistrationEntity toEntity(StudentRegistrationDTO studentRegistrationDTO);

    StudentRegistrationDTO entityTo(StudentRegistrationEntity studentRegistrationEntity);
}
