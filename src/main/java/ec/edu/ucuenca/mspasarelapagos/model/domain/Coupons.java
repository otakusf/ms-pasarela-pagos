package ec.edu.ucuenca.mspasarelapagos.model.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class Coupons {

    private Integer idCoupons;
    private String code;
    private String type;
    private BigDecimal discountPercentage;
    private Integer personLimit;
    private String description;
    private LocalDateTime validFrom;
    private LocalDateTime validTo;
    private Boolean status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}