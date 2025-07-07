package ec.edu.ucuenca.mspasarelapagos.model.dto;

import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentConfigurationEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NovaPaymentConfigDTO implements PaymentConfigDTO {

    private String termCode;
    private String bannerId;
    private long transferNumber;

    private final PaymentConfigurationEnum configType = PaymentConfigurationEnum.NOVA_PAYMENT;

    @Override
    public PaymentConfigurationEnum getConfigType() {
        return configType;
    }
}

