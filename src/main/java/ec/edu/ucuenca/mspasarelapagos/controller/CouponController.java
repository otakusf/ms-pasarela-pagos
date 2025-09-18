package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponUpdateDto;
import ec.edu.ucuenca.mspasarelapagos.service.CouponService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Class coupon controller by different process crud by coupon
 * 
 * @author mayra.llanos
 * @version 1.0.0
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/coupon")
public class CouponController {

    private final CouponService couponService;

    /**
     * Method that lists all coupons actives
     * 
     * @return List of coupons
     */
    @GetMapping("/all")
    public ResponseEntity<List<CouponDto>> listAllCoupons(@RequestParam @NotNull Long idOrigin) {
        List<CouponDto> listCoupon = couponService.listAllCouponsByOrigin(idOrigin);
        return ResponseEntity.ok().body(listCoupon);
    }

    /**
     * Method that creates coupon by object create coupon
     * 
     * @param couponCreate object with atributes necesary by create coupon
     * @return Coupon
     */

    @PostMapping("/createCoupon")
    public ResponseEntity<CouponDto> createCoupon(@Valid @RequestBody CouponCreateDto couponCreate) {
        CouponDto newCoupon = couponService.createCoupon(couponCreate);
        return ResponseEntity.ok().body(newCoupon);
    }

    /**
     * Method that searches coupon by id coupon
     * 
     * @param idCoupon id of coupon to find
     * @return coupon
     */
    @GetMapping("/findCouponById/{idCoupon}")
    public ResponseEntity<CouponDto> findCouponById(@PathVariable Long idCoupon) {
        CouponDto newCoupon = couponService.findCouponIdCoupon(idCoupon);
        return ResponseEntity.ok().body(newCoupon);
    }

    /**
     * Method that searches coupon by code coupon
     * 
     * @param codeCoupon code of coupon to find
     * @return coupon
     */
    @GetMapping("/findCouponByCode/{codeCoupon}")
    public ResponseEntity<CouponDto> findCouponByCode(@PathVariable String codeCoupon) {
        CouponDto newCoupon = couponService.findCouponCodeCoupon(codeCoupon);
        return ResponseEntity.ok().body(newCoupon);
    }

    /**
     * Method that updates coupon by object update coupon
     * 
     * @param coupon object with atributes necesary by update coupon
     * @return Coupon
     */
    @PutMapping("/updateCoupon")
    public ResponseEntity<CouponDto> updateCoupon(@RequestBody CouponUpdateDto coupon) {
        CouponDto newCoupon = couponService.updateCoupon(coupon);
        return ResponseEntity.ok().body(newCoupon);
    }

    /**
     * Method that deletes logic coupon by id coupon
     * 
     * @param idCoupon id of coupon to delete
     * @return coupon
     */
    @DeleteMapping("/deleteCoupon/{idCoupon}")
    public ResponseEntity<CouponDto> deleteCoupon(@PathVariable Long idCoupon) {
        CouponDto newCoupon = couponService.deleteCoupon(idCoupon);
        return ResponseEntity.ok().body(newCoupon);
    }

    /**
     * Method that validates vigent coupon and match course coupon with course bound
     * payment by id payment and code coupon
     * 
     * @param idPayment  id of payment to valid course coupon
     * @param codeCoupon code of coupon to valid course coupon and vigent coupon
     * @return coupon
     */
    @GetMapping("/validCoupon/{idPayment}/{codeCoupon}")
    public boolean validCoupon(@PathVariable Long idPayment, @PathVariable String codeCoupon) {
        return couponService.validCoupon(idPayment, codeCoupon);
    }

    /**
     * Method to lists all coupons active and vigent
     * 
     * @return listCoupon list of coupons active
     */
    @GetMapping("/listAllCouponsActive")
    public ResponseEntity<List<CouponDto>> listAllCouponsActive() {
        List<CouponDto> listCoupon = couponService.listAllCouponsActive();
        return ResponseEntity.ok().body(listCoupon);
    }

    // @GetMapping("/coupon/product/{idProduct}/type/{typeId}")
    // public ResponseEntity<CouponDto> getCouponByProductIdAndType(@PathVariable
    // Long idProduct,
    // @PathVariable Long typeId) {

    // return ResponseEntity.ok().body(
    // couponService.findCouponByProductIdAndTypeId(idProduct, typeId));
    // }

}
