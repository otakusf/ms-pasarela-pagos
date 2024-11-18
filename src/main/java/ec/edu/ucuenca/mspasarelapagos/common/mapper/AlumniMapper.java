package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.ApiResDto;

/**
 * Mapper for the entity Alumni and its DTO ApiResDto.
 * @author mayra.llanos
 * @version 1.0
 */
public interface AlumniMapper {
    /**
     * Convert an ApiResDto to an entity.
     * @param apiRes the object response
     * @return Long with id alumni
     */
    Long entityTo(ApiResDto apiRes);
}
