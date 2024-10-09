package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.TypeCouponDto;
import ec.edu.ucuenca.mspasarelapagos.service.TypeCouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/typeCoupon")
public class TypeCouponController {
    private final TypeCouponService typeCouponService;

    @PostMapping("/createTypeCoupon")
    public ResponseEntity<TypeCouponDto> createTypeCoupon(@RequestBody TypeCouponDto typeCoupon) {
        TypeCouponDto newTypeCoupon = typeCouponService.createTypeCoupon(typeCoupon);
        return ResponseEntity.ok().body(newTypeCoupon);
    }
}
