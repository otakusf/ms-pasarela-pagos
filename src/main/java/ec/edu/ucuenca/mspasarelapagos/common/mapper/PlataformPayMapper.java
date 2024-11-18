package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PlataformPayDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PlataformPayEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * Mapper for the entity Plataform pay and its DTO ApiResDto.
 * @author mayra.llanos
 * @version 1.0
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PlataformPayMapper {

    /**
     * Convert the DTO PlataformPayDto to the entity PlataformPayEntity.
     * @param plataformPay the plataformPay dto to transform
     * @return plataformPayEntity with the entity transformed
     */
    PlataformPayEntity toEntity (PlataformPayDto plataformPay);

    /**
     * Convert the entity PlataformPayEntity to the DTO PlataformPayDto.
     * @param plataformPayEntity the plataformPay entity to transform
     * @return plataformPay with the dto transformed
     */
    PlataformPayDto entityTo (PlataformPayEntity plataformPayEntity);

}
