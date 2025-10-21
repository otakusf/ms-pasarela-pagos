package ec.edu.ucuenca.mspasarelapagos.model.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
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
