package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponDto;

import java.util.List;

public interface CouponService {

    public CouponDto createCoupon(CouponCreateDto coupon);

    public CouponDto findCoupon(Long idCoupon);

    public CouponDto updateCoupon(CouponCreateDto coupon);

    public CouponDto deleteCoupon(Long idCoupon);

    public List<CouponDto> listAllCouponsActive();



}
