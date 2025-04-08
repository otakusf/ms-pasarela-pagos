package ec.edu.ucuenca.mspasarelapagos.model.interfaces;

import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentConfigurationEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public final class NovaCourseConfiguration implements PaymentConfiguration {

    public String termCode;
    public String programCode;
    public String lvlCode;

    // This is just to properly deserialize from the database
    public String configType;
    public String configurationType;

    @Override
    public PaymentConfigurationEnum getConfigurationType() {
        return PaymentConfigurationEnum.NOVA_COURSE;
    }

}
