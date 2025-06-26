package ec.edu.ucuenca.mspasarelapagos.model.dto;


import lombok.*;


import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BulkConfigurationBannerPaymentOrdersRequestDTO {
    @NotNull(message = "Configurations list cannot be null")
    @Valid
    private List<ConfigurationBannerPaymentOrdersRequestDTO> configurations;
}
