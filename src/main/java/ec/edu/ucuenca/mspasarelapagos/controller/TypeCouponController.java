package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.TypeCouponDto;
import ec.edu.ucuenca.mspasarelapagos.service.TypeCouponService;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Class type coupon controller by different process crud by type coupon
 * 
 * @author mayra.llanos
 * @version 1.0.0
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/typeCoupon")
public class TypeCouponController {
    private final TypeCouponService typeCouponService;

    @GetMapping("/all")
    public ResponseEntity<List<TypeCouponDto>> findAllTypeCoupon() {
        List<TypeCouponDto> listTypeCoupon = typeCouponService.listAllTypeCoupon();
        return ResponseEntity.ok().body(listTypeCoupon);
    }

    /**
     * Method to create a type coupon
     * 
     * @param typeCoupon, object type coupon
     * @return typeCoupon, new type coupon
     */
    @PostMapping("/createTypeCoupon")
    public ResponseEntity<TypeCouponDto> createTypeCoupon(@RequestBody TypeCouponDto typeCoupon) {
        TypeCouponDto newTypeCoupon = typeCouponService.createTypeCoupon(typeCoupon);
        return ResponseEntity.ok().body(newTypeCoupon);
    }
}
