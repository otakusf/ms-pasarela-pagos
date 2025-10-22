package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.EventBreakerDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ProductVirtualKeyBodyDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.EventBreakerEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ProductVirtualKeyEntity;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.ProductVirtualKeyBody;

import java.util.List;
import java.util.Map;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Mapper for the entity Payment and its DTO ApiResDto.
 * 
 * @author mayra.llanos
 * @version 1.0
 */

@Named("EventMapper") // This enables @Named method resolution within this interface
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = {})
public interface EventMapper {

    @Mapping(target = "virtualKey", source = "virtualKey", qualifiedByName = "mapEventBreakerKeyBody")
    @Mapping(target = "payments", ignore = true)
    EventBreakerDTO toDTO(EventBreakerEntity event);

    List<EventBreakerDTO> toListDTO(List<EventBreakerEntity> event);

    // @Mapping(target = "config", source = "paymentEntity.configs", qualifiedByName
    // = "mapActiveConfig")
    // PaymentDto entityTo(PaymentEntity paymentEntity);

    // @Named("mapPaymentList") // This makes it discoverable via qualifiedByName
    // default List<PaymentDto> mapPaymentList(List<PaymentEntity> payments) {
    // if (payments == null || payments.isEmpty()) {
    // return List.of();
    // }

    // return payments.stream().map(this::entityTo).collect(Collectors.toList());

    // }

    @Named("mapEventBreakerKeyBody")
    default ProductVirtualKeyBodyDTO mapEventBreakerKeyBody(ProductVirtualKeyEntity entity) {

        if (entity == null) {
            return null;
        }

        // For this case we only want the actual body of the virtual key
        ProductVirtualKeyBody body = entity.getKeyBody();
        ObjectMapper mapper = new ObjectMapper();

        ProductVirtualKeyBodyDTO dto = mapper.convertValue(body, ProductVirtualKeyBodyDTO.class);

        return dto;
    }

}
