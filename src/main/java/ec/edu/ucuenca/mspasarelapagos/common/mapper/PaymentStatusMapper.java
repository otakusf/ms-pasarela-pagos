package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.domain.PaymentStatus;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentStatusEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PaymentStatusMapper {

    PaymentStatusEntity toEntity (PaymentStatus paymentStatus);

    PaymentStatus entityTo (PaymentStatusEntity paymentStatusEntity);
}
