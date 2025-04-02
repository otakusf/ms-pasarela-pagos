package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PayphoneRecordDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PayphoneRecordEntity;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * Mapper for the entity Payment Coupon and its DTO ApiResDto.
 * 
 * @version 1.0
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PayphoneRecordMapper {

    @Mapping(source = "paymentOrder.idPaymentOrder", target = "idPaymentOrder")
    PayphoneRecordDTO entityTo(PayphoneRecordEntity payphoneRecordEntity);
}
