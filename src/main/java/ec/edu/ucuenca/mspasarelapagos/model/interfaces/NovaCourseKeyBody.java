package ec.edu.ucuenca.mspasarelapagos.model.interfaces;

import com.fasterxml.jackson.annotation.JsonIgnore;

import ec.edu.ucuenca.mspasarelapagos.model.enums.ProductVirtualKeyTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public final class NovaCourseKeyBody implements ProductVirtualKeyBody {

    public String termCode;
    public String programCode;
    public String lvlCode;
    public String crn;

    // This is just to properly deserialize from the database
    public String configType;

    @JsonIgnore
    @Override
    public ProductVirtualKeyTypeEnum getConfigType() {
        return ProductVirtualKeyTypeEnum.NOVA_COURSE;
    }

}
