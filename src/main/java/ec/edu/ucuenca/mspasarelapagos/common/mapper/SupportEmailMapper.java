package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import ec.edu.ucuenca.mspasarelapagos.model.dto.SupportEmailDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.SupportEmailEntity;

@Mapper(componentModel = "spring")
public interface SupportEmailMapper {
    // SupportEmailMapper INSTANCE = Mappers.getMapper(SupportEmailMapper.class);

    @Mapping(source = "origin.idOrigin", target = "originId")
    SupportEmailDto toDto(SupportEmailEntity entity);

    @Mapping(target = "origin", ignore = true)
    SupportEmailEntity toEntity(SupportEmailDto entity);

}