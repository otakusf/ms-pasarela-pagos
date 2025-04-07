package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.NovaCourseConfigDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentConfigDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.TicketConfigDTO;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.NovaCourseConfiguration;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.PaymentConfiguration;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.TicketConfiguration;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.SubclassExhaustiveStrategy;
import org.mapstruct.SubclassMapping;

/**
 * Mapper for the entity Origin and its DTO ApiResDto.
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, subclassExhaustiveStrategy = SubclassExhaustiveStrategy.RUNTIME_EXCEPTION)
public interface PaymentConfigMapper {

    @SubclassMapping(source = NovaCourseConfigDTO.class, target = NovaCourseConfiguration.class)
    @SubclassMapping(source = TicketConfigDTO.class, target = TicketConfiguration.class)
    PaymentConfiguration toConfig(PaymentConfigDTO config);

}
