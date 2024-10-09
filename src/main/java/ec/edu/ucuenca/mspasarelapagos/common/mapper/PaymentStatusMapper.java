package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentStatusDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentStatusEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PaymentStatusMapper {

    PaymentStatusEntity toEntity (PaymentStatusDto paymentStatus);

    PaymentStatusDto entityTo (PaymentStatusEntity paymentStatusEntity);
}
