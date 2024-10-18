package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class CouponUpdateDto {
    @NotBlank(message = "THE ID COUPON IS REQUIRED")
    private Long idCoupon;
    private String code;
    private Long typeCoupon;
    @DecimalMin(value = "0.00",message = "THE DISCOUNT PERCENTAGE MUST BE NUMBER POSITIVE")
    @Digits(integer = 12, fraction = 2,message = "THE DISCOUNT PERCENTAGE MUST BE DECIMAL WITH 2 DECIMALS")
    private BigDecimal discountPercentage;
    private String description;
    private LocalDateTime validFrom;
    @Future(message = "THE DATE(ValidTo) MUST BE GREATER THAN TODAY")
    private LocalDateTime validTo;
    private Boolean status;
    private Long idFaculty;
}