package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.SubOriginDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.SubOriginEmailConfigDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.SubOriginEmailDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.SubOriginEmailConfigEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.SubOriginEmailEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.SubOriginEntity;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * Mapper for the entity Origin and its DTO ApiResDto.
 * 
 * @author david.penafiel
 * @version 1.0
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = ProductVirtualKeyMapper.class)
public interface SubOriginMapper {

    /**
     * Convert an origin entity to an origin dto
     * 
     * @param originEntity the origin entity to transform
     * @return origin with the dto transformed
     */
    @Mapping(source = "origin.idOrigin", target = "originId")
    SubOriginDTO entityTo(SubOriginEntity subOriginEntity);

    SubOriginEmailDTO emailEntityTo(SubOriginEmailEntity emailEntity);

    @Mapping(target = "subOrigin", ignore = true)
    SubOriginEmailEntity toEmailEntity(SubOriginEmailDTO emailDTO);

    List<SubOriginEmailEntity> listToEmailEntity(List<SubOriginEmailDTO> emailDTO);

    @Mapping(source = "product.keyBody", target = "keyBody")
    @Mapping(source = "product.includeOriginEmail", target = "includeOriginEmail")
    SubOriginEmailConfigDTO emailConfigEntityTo(SubOriginEmailConfigEntity configEntity);

    List<SubOriginDTO> entityListTo(List<SubOriginEntity> originEntity);

    List<SubOriginEmailDTO> emailEntityListTo(List<SubOriginEmailEntity> originEntity);

    List<SubOriginEmailConfigDTO> emailConfigEntityListTo(List<SubOriginEmailConfigEntity> originEntity);

}
