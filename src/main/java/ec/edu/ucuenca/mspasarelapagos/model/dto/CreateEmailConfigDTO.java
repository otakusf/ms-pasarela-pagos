package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateEmailConfigDTO {

    @Builder.Default
    @JsonSetter(nulls = Nulls.SKIP)
    private Boolean includeOriginEmail = false;

    @NotNull(message = "Key body cannot be null")
    private ProductVirtualKeyBodyDTO keyBody;
}
