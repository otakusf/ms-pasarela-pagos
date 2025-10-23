package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.BillDataCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.BillDataDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BillDataEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * Mapper for the entity Bill and its DTO ApiResDto.
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface BillDataMapper {
    /**
     * Convert an billdata entity to bill data
     * 
     * @param billDataEntity to dto bank account
     * @return billdatadto with bill data dto
     */
    BillDataDto entityTo(BillDataEntity billDataEntity);

    /**
     * Convert an billdata dto to an entity bill data
     * 
     * @param billsDataDto to do bill data
     * @return BillDataEntity with bill data entity
     */

    @Mapping(target = "estaActivo", ignore = true)
    @Mapping(target = "fechaActualizacion", ignore = true)
    @Mapping(target = "fechaCreacion", ignore = true)
    @Mapping(target = "usuarioActualizacion", ignore = true)
    @Mapping(target = "usuarioCreacion", ignore = true)
    // @Mapping(target = "bannerRecord", ignore = true)
    // @Mapping(target = "issuer", ignore = true)
    // @Mapping(target = "paymentOrder", ignore = true)
    BillDataEntity toEntity(BillDataCreateDto billsDataDto);
}
