package ec.edu.ucuenca.mspasarelapagos.model.interfaces;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import ec.edu.ucuenca.mspasarelapagos.model.enums.ProductVirtualKeyTypeEnum;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "configType")
@JsonSubTypes({
        @JsonSubTypes.Type(value = NovaCourseKeyBody.class, name = "NOVA_COURSE"),
// @JsonSubTypes.Type(value = TicketConfiguration.class, name = "TICKET")
})
public sealed interface ProductVirtualKeyBody permits NovaCourseKeyBody {
    ProductVirtualKeyTypeEnum getConfigType();

}
