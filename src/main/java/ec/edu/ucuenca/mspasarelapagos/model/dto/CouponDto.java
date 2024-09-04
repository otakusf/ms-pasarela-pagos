package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Future;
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
    @DecimalMax(value = "2",message = "THE DISCOUNT PERCENTAGE MUST BE DECIMAL WITH 2 DECIMALS")
    private BigDecimal discountPercentage;
    @Digits(integer = 5, fraction = 0,message = "THE PERSON LIMIIT MUST BE A WHOLE NUMBER")
    private Integer personLimit;
    private String description;
    private LocalDateTime validFrom;
    @Future(message = "THE DATE(ValidTo) MUST BE GREATER THAN TODAY")
    private LocalDateTime validTo;
    private Boolean status;

}