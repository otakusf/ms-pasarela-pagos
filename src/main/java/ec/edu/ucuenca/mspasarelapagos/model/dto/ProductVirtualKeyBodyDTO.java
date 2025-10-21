package ec.edu.ucuenca.mspasarelapagos.model.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentConfigurationEnum;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "configType")
@JsonSubTypes({
        @JsonSubTypes.Type(value = NovaCourseBodyDTO.class, name = "NOVA_COURSE"),
// @JsonSubTypes.Type(value = TicketConfigDTO.class, name = "TICKET"),
})
public interface ProductVirtualKeyBodyDTO {

    PaymentConfigurationEnum getConfigType();
}
