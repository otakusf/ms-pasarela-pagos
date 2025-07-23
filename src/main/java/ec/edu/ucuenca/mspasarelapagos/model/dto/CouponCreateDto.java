package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Class dto couponCreate by create new coupon
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@Getter
@Setter
@AllArgsConstructor
public class CouponCreateDto {

    /**
     * id coupon for coupon
     */
    private Long idCoupon;
    /**
     * code coupon for coupon
     */
    private String code;
    /**
     * id of type coupon for search type coupon
     */
    @NotNull(message = "THE TYPE COUPON IS REQUIRED")
    private Long typeCoupon;

    @NotNull(message = "ORIGIN ID IS REQUIRED")
    private Long idOrigin;
    /**
     * discount percentage for coupon
     */
    @NotNull(message = "THE DISCOUNT PERCENTAGE IS REQUIRED")
    @DecimalMin(value = "0.00", message = "THE DISCOUNT PERCENTAGE MUST BE NUMBER POSITIVE")
    @Digits(integer = 12, fraction = 2, message = "THE DISCOUNT PERCENTAGE MUST BE DECIMAL WITH 2 DECIMALS")
    private BigDecimal discountPercentage;
    /**
     * description for coupon
     */
    private String description;
    /**
     * date until valid coupon
     */
    @NotNull(message = "THE DATE(ValidFrom) IS REQUIRED")
    private LocalDateTime validFrom;
    /**
     * date since is valid coupon
     */
    @NotNull(message = "THE DATE(ValidTo) IS REQUIRED")
    @Future(message = "THE DATE(ValidTo) MUST BE GREATER THAN TODAY")
    private LocalDateTime validTo;
    /**
     * status active or disabled for coupon
     */
    private Boolean status;
    /**
     * id faculty for search faculty and relation with coupon
     */
    private Long idFaculty;
}