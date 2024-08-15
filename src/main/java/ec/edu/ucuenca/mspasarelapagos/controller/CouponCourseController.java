package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.domain.CouponCourse;
import ec.edu.ucuenca.mspasarelapagos.service.CouponCourseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/couponCourse")
public class CouponCourseController {

    private final CouponCourseService couponCourseService;

    @PostMapping("/createCouponCourse/{idCoupon}/{idCourse}")
    public ResponseEntity<CouponCourse> createCouponCourse(@PathVariable Long idCoupon,@PathVariable Long idCourse) {
        CouponCourse newCouponCourse = couponCourseService.createCouponCourse(idCoupon, idCourse);
        return ResponseEntity.ok().body(newCouponCourse);
    }
}
