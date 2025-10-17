package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.OriginDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.OriginEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * Mapper for the entity Origin and its DTO ApiResDto.
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OriginMapper {

    /**
     * Convert an origin entity to an origin dto
     * 
     * @param originEntity the origin entity to transform
     * @return origin with the dto transformed
     */
    OriginDto entityTo(OriginEntity originEntity);

    /**
     * Convert an origin dto to an origin entity
     * 
     * @param origin the origin dto to transform
     * @return originEntity transformed
     */
    @Mapping(target = "usuarioCreacion", ignore = true)
    @Mapping(target = "estaActivo", ignore = true)
    @Mapping(target = "fechaActualizacion", ignore = true)
    @Mapping(target = "fechaCreacion", ignore = true)
    @Mapping(target = "usuarioActualizacion", ignore = true)
    OriginEntity toEntity(OriginDto origin);
}
