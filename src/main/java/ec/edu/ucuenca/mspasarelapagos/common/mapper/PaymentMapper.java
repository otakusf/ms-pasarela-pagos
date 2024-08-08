package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.domain.Payment;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PaymentMapper {

    Payment entityTo(PaymentEntity paymentEntity);

    PaymentEntity toEntity(Payment payment);
}
