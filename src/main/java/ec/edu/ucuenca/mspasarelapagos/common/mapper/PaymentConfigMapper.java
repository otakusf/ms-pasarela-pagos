package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.NovaCourseConfigDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentConfigDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.TicketConfigDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentConfigEntity;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.NovaCourseConfiguration;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.PaymentConfiguration;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.TicketConfiguration;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;
import org.mapstruct.SubclassExhaustiveStrategy;
import org.mapstruct.SubclassMapping;
import org.mapstruct.factory.Mappers;

/**
 * Mapper for the entity Origin and its DTO ApiResDto.
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, subclassExhaustiveStrategy = SubclassExhaustiveStrategy.RUNTIME_EXCEPTION)
public interface PaymentConfigMapper {

    // PaymentConfigMapper INSTANCE = Mappers.getMapper(PaymentConfigMapper.class);

    @SubclassMapping(source = NovaCourseConfigDTO.class, target = NovaCourseConfiguration.class)
    @SubclassMapping(source = TicketConfigDTO.class, target = TicketConfiguration.class)
    PaymentConfiguration toConfig(PaymentConfigDTO config);

    @SubclassMapping(target = NovaCourseConfigDTO.class, source = NovaCourseConfiguration.class)
    @SubclassMapping(target = TicketConfigDTO.class, source = TicketConfiguration.class)
    PaymentConfigDTO toDTO(PaymentConfiguration config);

    @Named("mapActiveConfig") // This makes it discoverable via qualifiedByName
    default PaymentConfigDTO mapActiveConfig(List<PaymentConfigEntity> configs) {
        if (configs == null || configs.isEmpty()) {
            return null;
        }
        return toDTO(configs.get(0).getConfig());
    }

}
