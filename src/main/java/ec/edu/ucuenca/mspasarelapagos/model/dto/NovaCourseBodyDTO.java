package ec.edu.ucuenca.mspasarelapagos.model.dto;

import ec.edu.ucuenca.mspasarelapagos.model.enums.ProductVirtualKeyTypeEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NovaCourseBodyDTO implements ProductVirtualKeyBodyDTO {
    public String crn;
    public String termCode;
    public String programCode;
    public String lvlCode;
    private final ProductVirtualKeyTypeEnum configType = ProductVirtualKeyTypeEnum.NOVA_COURSE;

    public ProductVirtualKeyTypeEnum getConfigType() {
        return configType;
    }

}
