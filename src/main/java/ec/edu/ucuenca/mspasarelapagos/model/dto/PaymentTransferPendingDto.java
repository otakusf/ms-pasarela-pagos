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
public class PaymentTransferPendingDto {
    @NotNull(message = "THE IMAGE IS REQUIRED")
    private MultipartFile fileImage;
    @NotNull(message = "THE ID PAYMENT IS REQUIRED")
    private Long idPayment;
    @NotNull(message = "THE IDENTIFICATION IS REQUIRED")
    private String identification;
}
