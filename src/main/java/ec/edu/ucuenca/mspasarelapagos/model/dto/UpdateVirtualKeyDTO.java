package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpdateVirtualKeyDTO {

    @NotNull(message = "Origin ID cannot be null")
    private Long originId;

    @NotNull(message = "Key body cannot be null")
    private ProductVirtualKeyBodyDTO keyBody;

    @Builder.Default
    private Boolean includeOriginEmail = null;

    @Builder.Default
    private Boolean allowBrokenEnrollment = null;

}
