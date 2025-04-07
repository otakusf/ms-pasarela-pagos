package ec.edu.ucuenca.mspasarelapagos.model.dto;

import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentConfigurationEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TicketConfigDTO implements PaymentConfigDTO {
    public String seat;

    private final PaymentConfigurationEnum configType = PaymentConfigurationEnum.TICKET;

    public PaymentConfigurationEnum getConfigType() {
        return configType;
    }

}
