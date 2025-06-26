package ec.edu.ucuenca.mspasarelapagos.model.dto;


import lombok.*;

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