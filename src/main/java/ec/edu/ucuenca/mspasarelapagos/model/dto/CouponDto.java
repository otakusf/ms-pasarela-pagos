package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class CouponDto {

    private Long idCoupon;
    private String code;
    private String type;
    @NotNull(message = "THE DISCOUNT PERCENTAGE IS REQUIRED")
    @DecimalMin(value = "0.00",message = "THE DISCOUNT PERCENTAGE MUST BE NUMBER POSITIVE")
    @Digits(integer = 6, fraction = 2,message = "THE DISCOUNT PERCENTAGE MUST BE DECIMAL WITH 2 DECIMALS")
    private BigDecimal discountPercentage;
    @DecimalMin(value = "0.00",message = "THE PERSON LIMIT MUST BE NUMBER POSITIVE")
    @Digits(integer = 5, fraction = 0,message = "THE PERSON LIMIIT MUST BE A WHOLE NUMBER")
    private Integer personLimit;
    private String description;
    @NotNull(message = "THE DATE(ValidFrom) IS REQUIRED")
    private LocalDateTime validFrom;
    @NotNull(message = "THE DATE(ValidTo) IS REQUIRED")
    @Future(message = "THE DATE(ValidTo) MUST BE GREATER THAN TODAY")
    private LocalDateTime validTo;
    private Boolean status;

}