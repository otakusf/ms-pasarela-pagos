package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponUpdateDto;

import java.util.List;

/**
 * Class service to Coupon
 * 
 * @author mayra.llanos
 * @version 1.0
 */
public interface CouponService {

    /**
     * Method to create a Coupon
     * 
     * @param coupon the data transfer object containing the information to create a
     *               Coupon
     * @return CouponDto the created Coupon
     */
    public CouponDto createCoupon(CouponCreateDto coupon);

    /**
     * Method to find a Coupon by ID
     * 
     * @param idCoupon the ID of the Coupon to find
     * @return CouponDto the found Coupon
     */
    public CouponDto findCouponIdCoupon(Long idCoupon);

    /**
     * Method to find a Coupon by code
     * 
     * @param codeCoupon the code of the Coupon to find
     * @return CouponDto the found Coupon
     */
    public CouponDto findCouponCodeCoupon(String codeCoupon);

    /**
     * Method to update a Coupon
     * 
     * @param coupon the data transfer object containing the updated information for
     *               a Coupon
     * @return CouponDto the updated Coupon
     */
    public CouponDto updateCoupon(CouponUpdateDto coupon);

    /**
     * Method to delete a Coupon
     * 
     * @param idCoupon the ID of the Coupon to delete
     * @return CouponDto the deleted Coupon
     */
    public CouponDto deleteCoupon(Long idCoupon);

    /**
     * Method to validate a Coupon
     * 
     * @param idPayment  the ID of the payment
     * @param codeCoupon the code of the Coupon to validate
     * @return boolean true if the Coupon is valid, false otherwise
     */
    public boolean validCoupon(Long idPayment, String codeCoupon);

    /**
     * Method to list all active Coupons
     * 
     * @return List<CouponDto> the list of all active Coupons
     */
    public List<CouponDto> listAllCouponsActive();

    public List<CouponDto> listAllCoupons();

    public List<CouponDto> listAllCouponsByOrigin(Long originId);

    public CouponDto findCouponByProductIdAndTypeId(Long idCoupon, Long typeId);

}
