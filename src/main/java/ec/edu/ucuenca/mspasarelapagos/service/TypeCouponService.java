package ec.edu.ucuenca.mspasarelapagos.service;

import java.util.List;

import ec.edu.ucuenca.mspasarelapagos.model.dto.TypeCouponDto;

public interface TypeCouponService {
    public TypeCouponDto createTypeCoupon(TypeCouponDto typeCoupon);

    public List<TypeCouponDto> listAllTypeCoupon();
}
