package ec.edu.ucuenca.mspasarelapagos.model.interfaces;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentConfigurationEnum;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "configType")
@JsonSubTypes({
        @JsonSubTypes.Type(value = NovaCourseConfiguration.class, name = "NOVA_COURSE"),
        @JsonSubTypes.Type(value = TicketConfiguration.class, name = "TICKET"),
        @JsonSubTypes.Type(value = NovaPaymentConfiguration.class, name = "NOVA_PAYMENT")
})
public sealed interface PaymentConfiguration permits NovaCourseConfiguration, TicketConfiguration, NovaPaymentConfiguration {
    PaymentConfigurationEnum getConfigType();
}
