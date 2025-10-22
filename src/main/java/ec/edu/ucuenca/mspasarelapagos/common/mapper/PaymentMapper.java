package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ProductVirtualKeyBodyDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ProductVirtualKeyEntity;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.ProductVirtualKeyBody;

import java.util.List;
import java.util.stream.Collectors;

import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;

/**
 * Mapper for the entity Payment and its DTO ApiResDto.
 * 
 * @author mayra.llanos
 * @version 1.0
 */

@Named("PaymentMapper") // This enables @Named method resolution within this interface
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = { ProductVirtualKeyMapper.class })
public interface PaymentMapper {

    PaymentEntity toEntity(PaymentDto payment);

    // @Mapping(target = "config", source = "paymentEntity.configs", qualifiedByName
    // = "mapActiveConfig")
    @Mapping(target = "product", source = "product.keyBody")
    PaymentDto entityTo(PaymentEntity paymentEntity);

    @Named("mapPaymentList") // This makes it discoverable via qualifiedByName
    default List<PaymentDto> mapPaymentList(List<PaymentEntity> payments) {
        if (payments == null || payments.isEmpty()) {
            return List.of();
        }

        return payments.stream().map(this::entityTo).collect(Collectors.toList());

    }

    // @Named("mapProductKey")
    // default ProductVirtualKeyBodyDTO mapProductKey(
    // ProductVirtualKeyEntity virtualKeyEntity,
    // @Context ProductVirtualKeyMapper keyMapper) {

    // if (virtualKeyEntity == null)
    // return null;
    // ProductVirtualKeyBody keyBody = virtualKeyEntity.getKeyBody();

    // // Delegate to ProductVirtualKeyMapper
    // return keyMapper.toKeyBodyDTO(keyBody);
    // }

}
