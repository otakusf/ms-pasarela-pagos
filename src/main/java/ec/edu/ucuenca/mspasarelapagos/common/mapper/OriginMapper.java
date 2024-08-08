package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.domain.Origin;
import ec.edu.ucuenca.mspasarelapagos.model.entity.OriginEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OriginMapper {

    Origin entityTo(OriginEntity originEntity);

    OriginEntity toEntity(Origin origin);
}
