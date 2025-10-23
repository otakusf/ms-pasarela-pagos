package ec.edu.ucuenca.mspasarelapagos.service;

import java.util.List;
import java.util.Map;

import ec.edu.ucuenca.mspasarelapagos.model.dto.AutoDiscountConfigDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ProductVirtualKeyBodyDTO;

/**
 * Class service to Type coupon
 * 
 * @author jonnathan.valdez
 * @version 1.0
 */
public interface AutomaticDiscountConfigService {
    /**
     * Method to create a type coupon
     * 
     * @param typeCoupon the data transfer object containing the information to
     *                   create a type coupon
     * @return TypeCouponDto the created type coupon
     */
    public List<AutoDiscountConfigDTO> getAutoConfigCoupons(Long originId, ProductVirtualKeyBodyDTO keyBody);
}
