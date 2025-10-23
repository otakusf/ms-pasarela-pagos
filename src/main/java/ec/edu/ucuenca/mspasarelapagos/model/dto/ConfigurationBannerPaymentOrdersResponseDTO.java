package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Builder;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConfigurationBannerPaymentOrdersResponseDTO {
    private Long id;
    private String termCode;
    private String orderTypeCode;
    private String programCode;
    private LocalDateTime maximumDatePayment;
}
