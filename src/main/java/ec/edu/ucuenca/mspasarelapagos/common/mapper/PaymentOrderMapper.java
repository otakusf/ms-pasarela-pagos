package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * Mapper for the entity PaymentOrder and its DTO PaymentOrderDto.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = { PlataformPayMapper.class,
        BillDataMapper.class, PaymentMapper.class, PaymentConfigMapper.class })
public interface PaymentOrderMapper {

    /**
     * Convert a PaymentOrderEntity to a PaymentOrderDto.
     *
     * @param entity the PaymentOrderEntity to transform
     * @return the PaymentOrderDto transformed
     */
    @Mapping(target = "payments", source = "payments", qualifiedByName = "mapPaymentList")
    PaymentOrderDto entityToDto(PaymentOrderEntity entity);

    /**
     * Convert a PaymentOrderDto to a PaymentOrderEntity.
     *
     * @param dto the PaymentOrderDto to transform
     * @return the PaymentOrderEntity transformed
     */
    PaymentOrderEntity dtoToEntity(PaymentOrderDto dto);

    /**
     * Convert a list of PaymentOrderEntity to a list of PaymentOrderDto.
     *
     * @param entities the list of PaymentOrderEntity to transform
     * @return the list of PaymentOrderDto transformed
     */
    List<PaymentOrderDto> entitiesToDtos(List<PaymentOrderEntity> entities);

    /**
     * Convert a list of PaymentOrderDto to a list of PaymentOrderEntity.
     *
     * @param dtos the list of PaymentOrderDto to transform
     * @return the list of PaymentOrderEntity transformed
     */
    List<PaymentOrderEntity> dtosToEntities(List<PaymentOrderDto> dtos);
}
