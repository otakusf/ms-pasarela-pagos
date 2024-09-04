package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PlataformPayDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PlataformPayEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PlataformPayMapper {
    
    PlataformPayEntity toEntity (PlataformPayDto plataformPay);

    PlataformPayDto entityTo (PlataformPayEntity plataformPayEntity);

}
