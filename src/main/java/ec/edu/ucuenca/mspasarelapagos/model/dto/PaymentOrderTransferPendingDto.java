package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PaymentOrderTransferPendingDto {
    /**
     * file image for upload in alfresco
     */
    @NotNull(message = "THE IMAGE IS REQUIRED")
    private MultipartFile fileImage;
    /**
     * id payment for relation with image transfer
     */
    @NotNull(message = "THE ID PAYMENT ORDER IS REQUIRED")
    private Long idPaymentOrder;
}
