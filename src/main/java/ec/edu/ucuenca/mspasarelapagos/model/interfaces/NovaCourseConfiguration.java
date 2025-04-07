package ec.edu.ucuenca.mspasarelapagos.model.interfaces;

import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentConfigurationEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Builder
@AllArgsConstructor
@Data
public final class NovaCourseConfiguration implements PaymentConfiguration {

    public String termCode;
    public String programCode;
    public String lvlCode;

    @Override
    public PaymentConfigurationEnum getConfigurationType() {
        return PaymentConfigurationEnum.NOVA_COURSE;
    }

}
