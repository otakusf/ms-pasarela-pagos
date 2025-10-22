package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateVirtualKeyDTO {

    @NotNull(message = "Key type cannot be null")
    @NotEmpty(message = "Key type cannot be empty")
    private String keyType;

    @NotNull(message = "Origin ID cannot be null")
    private Long originId;

    @Builder.Default
    private Boolean includeOriginEmail = true;

    @NotNull(message = "Key body cannot be null")
    private ProductVirtualKeyBodyDTO keyBody;
}
