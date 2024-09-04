package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseDto;
import ec.edu.ucuenca.mspasarelapagos.service.CouponCourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/couponCourse")
public class CouponCourseController {

    private final CouponCourseService couponCourseService;

    @PostMapping("/createCouponCourse/{idCoupon}/{idCourse}")
    public ResponseEntity<CouponCourseDto> createCouponCourse(@PathVariable Long idCoupon,@PathVariable Long idCourse) {
        CouponCourseDto newCouponCourse = couponCourseService.createCouponCourse(idCoupon, idCourse);
        return ResponseEntity.ok().body(newCouponCourse);
    }
}
