package ec.edu.ucuenca.mspasarelapagos.model.dto;

import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentConfigurationEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NovaCourseBodyDTO implements ProductVirtualKeyBodyDTO {
    public String crn;
    public String termCode;
    public String programCode;
    public String lvlCode;
    private final PaymentConfigurationEnum configType = PaymentConfigurationEnum.NOVA_COURSE;

    public PaymentConfigurationEnum getConfigType() {
        return configType;
    }

}
