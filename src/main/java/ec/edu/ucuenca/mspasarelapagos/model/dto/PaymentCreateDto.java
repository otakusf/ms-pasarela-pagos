package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Class dto object natural person
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PaymentCreateDto {
    /**
     * id payment for new payment
     */
    private Long idPayment;
    /**
     * identification person for new payment
     */
    @NotNull(message = "THE IDENTIFICATION PERSON IS REQUIRED")
    private String identification;
    /**
     * name person for new payment
     */
    @NotNull(message = "THE ID ORIGIN IS REQUIRED")
    @Min(value = 0, message = "THE ORIGIN ID MUST BE NUMBER POSITIVE")
    @Digits(integer = 12, fraction = 0, message = "THE ORIGIN ID MUST BE INTEGER")
    private Long originId;
    /**
     * course id for relation with payment
     */
    // @NotNull(message = "THE PRODUCT ID IS REQUIRED")
    // private String productId;

    @NotNull(message = "THE COURSE NAME IS REQUIRED")
    private String productName;

    /**
     * original amount for new payment or down amount
     */
    @NotNull(message = "THE ORIGINAL AMOUNT IS REQUIRED")
    @DecimalMin(value = "0.00", message = "THE ORIGINAL AMOUNT LIMIT MUST BE NUMBER POSITIVE")
    @Digits(integer = 12, fraction = 2, message = "THE ORIGINAL AMOUNT MUST BE A WHOLE NUMBER")
    private BigDecimal originalAmount;
    /**
     * number of hours that adds to the date vigent for new payment
     */
    @NotNull(message = "THE HOURS VIGENT IS REQUIRED")
    @Digits(integer = 12, fraction = 0, message = "THE HOUR VIGENT MUST BE INTEGER")
    @Min(value = 0, message = "THE HOUR VIGENT MUST BE NUMBER POSITIVE")
    private Integer hourVigent;

    // @NotNull(message = "A CONFIGURATION IS REQUIRED")
    // private PaymentConfigDTO config;

    @NotNull(message = "A CONFIGURATION IS REQUIRED")
    private ProductVirtualKeyBodyDTO product;

}
