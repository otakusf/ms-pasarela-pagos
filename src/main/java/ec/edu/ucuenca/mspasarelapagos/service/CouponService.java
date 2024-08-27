package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.domain.Coupon;

import java.util.List;

public interface CouponService {

    public Coupon createCoupon(Coupon coupon);

    public Coupon findCoupon(Long idCoupon);

    public Coupon updateCoupon(Coupon coupon);

    public Coupon deleteCoupon(Long idCoupon);

    public List<Coupon> listAllCouponsActive();

}
