package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponUpdateDto;

import java.util.List;

public interface CouponService {

    public CouponDto createCoupon(CouponCreateDto coupon);

    public CouponDto findCouponIdCoupon(Long idCoupon);

    public CouponDto findCouponCodeCoupon(String codeCoupon);

    public CouponDto updateCoupon(CouponUpdateDto coupon);

    public CouponDto deleteCoupon(Long idCoupon);

    public boolean validCoupon(Long idPayment, String codeCoupon);

    public List<CouponDto> listAllCouponsActive();

    public List<CouponDto> listAllCoupons();

}
