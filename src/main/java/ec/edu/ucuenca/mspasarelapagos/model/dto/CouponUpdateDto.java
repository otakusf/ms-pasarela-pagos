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
/**
 * Class dto object coupon by update data of coupon
 * @author mayra.llanos
 * @version 1.0
 */
@Getter
@Setter
@AllArgsConstructor
public class CouponUpdateDto {
    /**
     * id coupon for coupon
     */
    @NotBlank(message = "THE ID COUPON IS REQUIRED")
    private Long idCoupon;
    /**
     * new code coupon for update
     */
    private String code;
    /**
     * new typeCoupon for update
     */
    private Long typeCoupon;
    /**
     * new discount percentage for update
     */
    @DecimalMin(value = "0.00",message = "THE DISCOUNT PERCENTAGE MUST BE NUMBER POSITIVE")
    @Digits(integer = 12, fraction = 2,message = "THE DISCOUNT PERCENTAGE MUST BE DECIMAL WITH 2 DECIMALS")
    private BigDecimal discountPercentage;
    /**
     * new description for update
     */
    private String description;
    /**
     * new since valid date from for update
     */
    private LocalDateTime validFrom;
    @Future(message = "THE DATE(ValidTo) MUST BE GREATER THAN TODAY")
    /**
     * new until valid date to for update
     */
    private LocalDateTime validTo;
    /**
     * new status for update
     */
    private Boolean status;
    /**
     * new idFaculty relation for update
     */
    private Long idFaculty;
}