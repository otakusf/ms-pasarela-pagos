package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConfigurationBannerPaymentOrdersRequestDTO {
    private String termCode;
    private String orderTypeCode;
    private String programCode;
    private LocalDateTime maximumDatePayment;
}
