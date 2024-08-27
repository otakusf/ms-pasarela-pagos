package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.domain.Coupon;
import ec.edu.ucuenca.mspasarelapagos.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/coupon")
public class CouponController {

    private final CouponService couponService;

    @PostMapping("/createCoupon/")
    public ResponseEntity<Coupon> createCoupon(@RequestBody Coupon coupon) {
        Coupon newCoupon = couponService.createCoupon(coupon);
        return ResponseEntity.ok().body(newCoupon);
    }

    @PostMapping("/findCoupon/{idCoupon}")
    public ResponseEntity<Coupon> findCoupon(@PathVariable Long idCoupon) {
        Coupon newCoupon = couponService.findCoupon(idCoupon);
        return ResponseEntity.ok().body(newCoupon);
    }

    @PostMapping("/updateCoupon/")
    public ResponseEntity<Coupon> updateCoupon(@RequestBody Coupon coupon) {
        Coupon newCoupon = couponService.updateCoupon(coupon);
        return ResponseEntity.ok().body(newCoupon);
    }

    @PostMapping("/deleteCoupon/{idCoupon}")
    public ResponseEntity<Coupon> deleteCoupon(@PathVariable Long idCoupon) {
        Coupon newCoupon = couponService.deleteCoupon(idCoupon);
        return ResponseEntity.ok().body(newCoupon);
    }

    @PostMapping("/listAllCouponsActive/")
    public ResponseEntity<List<Coupon>> listAllCouponsActive() {
         List<Coupon> listCoupon = couponService.listAllCouponsActive();
         return ResponseEntity.ok().body(listCoupon);
    }
}
