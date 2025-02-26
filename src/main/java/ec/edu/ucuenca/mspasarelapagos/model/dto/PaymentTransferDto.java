package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PaymentTransferDto {

    /**
     * ID of the related payment.
     */
    @NotNull(message = "Payment ID cannot be null")
    private Long paymentOrderId;

    /**
     * ID of the bank account where the payment was made.
     */
    @NotNull(message = "Bank account ID cannot be null")
    private Long bankAccountId;

    /**
     * The reason or purpose for making the payment.
     */
    @NotNull(message = "Payment reason cannot be null")
    private String paymentReason;

    /**
     * Reference number provided by the bank for the transfer.
     */
    @NotNull(message = "Reference number cannot be null")
    private String referenceNumber;

    /**
     * The date the transfer was made.
     */
    @NotNull(message = "Transfer date cannot be null")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    private LocalDateTime transferDate;

    private String imageId;

    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    private LocalDateTime uploadDate;

    @NotNull
    private String originAccountNumber;

    @NotNull
    private String accountHolder;

}
