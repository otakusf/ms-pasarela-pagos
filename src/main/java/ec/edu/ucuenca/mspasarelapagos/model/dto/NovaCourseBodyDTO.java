package ec.edu.ucuenca.mspasarelapagos.model.dto;

import ec.edu.ucuenca.mspasarelapagos.model.enums.ProductVirtualKeyTypeEnum;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NovaCourseBodyDTO implements ProductVirtualKeyBodyDTO {

    @NotNull(message = "CRN is required")
    public String crn;
    @NotNull(message = "termCode is required")
    public String termCode;
    @NotNull(message = "programCode is required")
    public String programCode;
    @NotNull(message = "lvlCode is required")
    public String lvlCode;
    @NotNull(message = "configType is required")
    private final ProductVirtualKeyTypeEnum configType = ProductVirtualKeyTypeEnum.NOVA_COURSE;

    public ProductVirtualKeyTypeEnum getConfigType() {
        return configType;
    }

}
