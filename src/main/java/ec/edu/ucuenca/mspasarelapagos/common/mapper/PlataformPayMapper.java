package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.domain.PlataformPay;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PlataformPayEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PlataformPayMapper {
    PlataformPayEntity toEntity (PlataformPay plataformPay);

    PlataformPay entityTo (PlataformPayEntity plataformPayEntity);
}
