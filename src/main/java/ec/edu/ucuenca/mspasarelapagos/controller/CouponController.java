package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponUpdateDto;
import ec.edu.ucuenca.mspasarelapagos.service.CouponService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/coupon")
public class CouponController {

    private final CouponService couponService;

    @GetMapping("/all")
    public ResponseEntity<List<CouponDto>> listAllCoupons() {
        List<CouponDto> listCoupon = couponService.listAllCoupons();
        return ResponseEntity.ok().body(listCoupon);
    }

    @PostMapping("/createCoupon/")
    public ResponseEntity<CouponDto> createCoupon(@Valid @RequestBody CouponCreateDto coupon) {
        CouponDto newCoupon = couponService.createCoupon(coupon);
        return ResponseEntity.ok().body(newCoupon);
    }

    @GetMapping("/findCouponById/{idCoupon}")
    public ResponseEntity<CouponDto> findCouponById(@PathVariable Long idCoupon) {
        CouponDto newCoupon = couponService.findCouponIdCoupon(idCoupon);
        return ResponseEntity.ok().body(newCoupon);
    }

    @GetMapping("/findCouponByCode/{codeCoupon}")
    public ResponseEntity<CouponDto> findCouponByCode(@PathVariable String codeCoupon) {
        CouponDto newCoupon = couponService.findCouponCodeCoupon(codeCoupon);
        return ResponseEntity.ok().body(newCoupon);
    }

    @PutMapping("/updateCoupon/")
    public ResponseEntity<CouponDto> updateCoupon(@RequestBody CouponUpdateDto coupon) {
        CouponDto newCoupon = couponService.updateCoupon(coupon);
        return ResponseEntity.ok().body(newCoupon);
    }

    @DeleteMapping("/deleteCoupon/{idCoupon}")
    public ResponseEntity<CouponDto> deleteCoupon(@PathVariable Long idCoupon) {
        CouponDto newCoupon = couponService.deleteCoupon(idCoupon);
        return ResponseEntity.ok().body(newCoupon);
    }

    @GetMapping("/validCoupon/{idPayment}/{codeCoupon}")
    public boolean validCoupon(@PathVariable Long idPayment, @PathVariable String codeCoupon) {
        return couponService.validCoupon(idPayment, codeCoupon);
    }

    @GetMapping("/listAllCouponsActive")
    public ResponseEntity<List<CouponDto>> listAllCouponsActive() {
        List<CouponDto> listCoupon = couponService.listAllCouponsActive();
        return ResponseEntity.ok().body(listCoupon);
    }

}
