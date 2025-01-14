package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * Mapper for the entity Payment and its DTO ApiResDto.
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PaymentMapper {

    /**
     * Convert an payment entity to an payment dto
     * 
     * @param paymentEntity the payment entity to transform
     * @return payment with the dto transformed
     */
    PaymentDto entityTo(PaymentEntity paymentEntity);

    /**
     * Convert an payment dto to an payment entity
     * 
     * @param payment the payment dto to transform
     * @return paymentEntity with the entity transformed
     */
    PaymentEntity toEntity(PaymentDto payment);

}
