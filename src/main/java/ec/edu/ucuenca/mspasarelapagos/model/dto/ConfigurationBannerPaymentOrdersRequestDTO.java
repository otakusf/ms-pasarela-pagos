package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.*;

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
