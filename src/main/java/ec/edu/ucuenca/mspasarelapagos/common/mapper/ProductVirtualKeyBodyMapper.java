package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.NovaCourseBodyDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ProductVirtualKeyBodyDTO;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.NovaCourseKeyBody;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.ProductVirtualKeyBody;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.SubclassExhaustiveStrategy;
import org.mapstruct.SubclassMapping;

/**
 * Mapper for the entity Origin and its DTO ApiResDto.
 * 
 * @author david.penafiel
 * @version 1.0
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, subclassExhaustiveStrategy = SubclassExhaustiveStrategy.RUNTIME_EXCEPTION)
public interface ProductVirtualKeyBodyMapper {

    // PaymentConfigMapper INSTANCE = Mappers.getMapper(PaymentConfigMapper.class);

    @SubclassMapping(source = NovaCourseBodyDTO.class, target = NovaCourseKeyBody.class)
    ProductVirtualKeyBody toConfig(ProductVirtualKeyBodyDTO config);

    @SubclassMapping(source = NovaCourseKeyBody.class, target = NovaCourseBodyDTO.class)
    ProductVirtualKeyBodyDTO toDTO(ProductVirtualKeyBody config);

    // @Named("mapActiveConfig") // This makes it discoverable via qualifiedByName
    // default PaymentConfigDTO mapActiveConfig(List<> configs) {
    // if (configs == null || configs.isEmpty()) {
    // return null;
    // }
    // return toDTO(configs.get(0).getConfig());
    // }

}
