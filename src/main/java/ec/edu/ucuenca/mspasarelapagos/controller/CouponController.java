package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponDto;
import ec.edu.ucuenca.mspasarelapagos.service.CouponService;
import jakarta.validation.Valid;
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
    public ResponseEntity<CouponDto> createCoupon(@Valid @RequestBody CouponCreateDto coupon) {
        CouponDto newCoupon = couponService.createCoupon(coupon);
        return ResponseEntity.ok().body(newCoupon);
    }

    @PostMapping("/findCouponById/{idCoupon}")
    public ResponseEntity<CouponDto> findCouponById(@PathVariable Long idCoupon) {
        CouponDto newCoupon = couponService.findCouponIdCoupon(idCoupon);
        return ResponseEntity.ok().body(newCoupon);
    }

    @PostMapping("/findCouponByCode/{codeCoupon}")
    public ResponseEntity<CouponDto> findCouponByCode(@PathVariable String codeCoupon) {
        CouponDto newCoupon = couponService.findCouponCodeCoupon(codeCoupon);
        return ResponseEntity.ok().body(newCoupon);
    }

    @PostMapping("/updateCoupon/")
    public ResponseEntity<CouponDto> updateCoupon(@RequestBody CouponCreateDto coupon) {
        CouponDto newCoupon = couponService.updateCoupon(coupon);
        return ResponseEntity.ok().body(newCoupon);
    }

    @PostMapping("/deleteCoupon/{idCoupon}")
    public ResponseEntity<CouponDto> deleteCoupon(@PathVariable Long idCoupon) {
        CouponDto newCoupon = couponService.deleteCoupon(idCoupon);
        return ResponseEntity.ok().body(newCoupon);
    }

    @PostMapping("/validCoupon/{idPayment}/{codeCoupon}")
    public boolean validCoupon(@PathVariable Long idPayment,@PathVariable String codeCoupon){
        return couponService.validCoupon(idPayment, codeCoupon);
    }

    @PostMapping("/listAllCouponsActive/")
    public ResponseEntity<List<CouponDto>> listAllCouponsActive() {
         List<CouponDto> listCoupon = couponService.listAllCouponsActive();
         return ResponseEntity.ok().body(listCoupon);
    }

    @PostMapping("/findCouponPrueba/{codeCoupon}")
    public ResponseEntity<CouponDto> findCouponPrueba(@PathVariable String codeCoupon) {
        CouponDto newCoupon = couponService.findPrueba(codeCoupon);
        return ResponseEntity.ok().body(newCoupon);
    }
}
