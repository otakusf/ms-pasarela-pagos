package ec.edu.ucuenca.mspasarelapagos.model.interfaces;

import com.fasterxml.jackson.annotation.JsonIgnore;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentConfigurationEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public final class NovaPaymentConfiguration implements PaymentConfiguration{
    public String termCode;
    public String bannerId;
    public long transferNumber;
    public String configType;

    @JsonIgnore
    @Override
    public PaymentConfigurationEnum getConfigType() {
        return PaymentConfigurationEnum.NOVA_PAYMENT;
    }
}
