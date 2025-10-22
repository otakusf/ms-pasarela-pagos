package ec.edu.ucuenca.mspasarelapagos.model.dto;

import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentStatus;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.ProductVirtualKeyBody;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * Class dto object payment
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentDto {
    /**
     * id payment
     */
    private Long idPayment;
    /**
     * public code of payment
     */
    @NotNull(message = "THE PUBLIC ID IS REQUIRED")
    private String publicCode;
    /**
     * id person of relation with payment
     */
    @NotNull(message = "THE ID PERSON IS REQUIRED")
    private String idPerson;
    /**
     * identification of person of relation with payment
     */
    @NotNull(message = "THE IDENTIFICATION PERSON IS REQUIRED")
    private String identification;
    /**
     * payment status of payment
     */
    @NotNull(message = "THE ID PAYMENT STATUS IS REQUIRED")
    private PaymentStatus paymentStatus;
    /**
     * plataform pay of payment
     */
    @NotNull(message = "THE ID PLATAFORM PAY IS REQUIRED")
    private PlataformPayDto plataformPay;
    /**
     * origin of payment
     */
    @NotNull(message = "THE ID ORIGIN IS REQUIRED")
    private OriginDto origin;
    /**
     * id course relation with payment
     */
    // @NotNull(message = "THE ID PRODUCT IS REQUIRED")
    // private String productId;

    @NotNull(message = "THE PRODUCT NAME IS REQUIRED")
    private String productName;

    /**
     * original amount of payment
     */
    @NotNull(message = "THE ORIGINAL AMOUNT IS REQUIRED")
    @DecimalMin(value = "0.00", message = "THE ORIGINAL AMOUNT MUST BE NUMBER POSITIVE")
    @Digits(integer = 12, fraction = 2, message = "THE ORIGINAL AMOUNT MUST BE A WHOLE NUMBER")
    private BigDecimal originalAmount;
    /**
     * total discount amount of payment
     */
    @DecimalMin(value = "0.00", message = "THE TOTAL DISCOUNT AMOUNT LIMIT MUST BE NUMBER POSITIVE")
    @Digits(integer = 12, fraction = 2, message = "THE TOTAL DISCOUNT AMOUNT MUST BE A WHOLE NUMBER")
    private BigDecimal totalDiscountAmount;
    /**
     * total amount of payment
     */
    @DecimalMin(value = "0.00", message = "THE TOTAL AMOUNT  MUST BE NUMBER POSITIVE")
    @Digits(integer = 12, fraction = 2, message = "THE TOTAL AMOUNT MUST BE A WHOLE NUMBER")
    private BigDecimal totalAmount;
    /**
     * date until which the payment is valid
     */
    @Future(message = "THE DATE(VALID) MUST BE GREATER THAN TODAY")
    private LocalDateTime vigent;
    /**
     * image id upload in alfresco for transfer payment
     */

    private String observation;

    // private PaymentConfigDTO config;
    private ProductVirtualKeyBodyDTO product;

    private Date fechaCreacion;
}
