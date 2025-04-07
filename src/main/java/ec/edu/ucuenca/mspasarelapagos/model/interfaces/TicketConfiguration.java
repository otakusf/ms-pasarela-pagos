package ec.edu.ucuenca.mspasarelapagos.model.interfaces;

import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentConfigurationEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Builder
@AllArgsConstructor
@Data
public final class TicketConfiguration implements PaymentConfiguration {

    public String seat;

    @Override
    public PaymentConfigurationEnum getConfigurationType() {
        return PaymentConfigurationEnum.TICKET;
    }

}
