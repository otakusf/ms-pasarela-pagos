package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PaymentStatusMapper {

    PaymentStatusEntity toEntity (PaymentStatusDto paymentStatus);

    PaymentStatusDto entityTo (PaymentStatusEntity paymentStatusEntity);
}
