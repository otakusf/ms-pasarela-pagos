package ec.edu.ucuenca.mspasarelapagos.service;

import java.util.List;

import ec.edu.ucuenca.mspasarelapagos.model.dto.TypeCouponDto;
/**
 * Class service to Type coupon
 * @author jonnathan.valdez
 * @version 1.0
 */
public interface TypeCouponService {
    /**
     * Method to create a type coupon
     * @param typeCoupon the data transfer object containing the information to create a type coupon
     * @return TypeCouponDto the created type coupon
     */
    public TypeCouponDto createTypeCoupon(TypeCouponDto typeCoupon);

    public List<TypeCouponDto> listAllTypeCoupon();
}
