package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseListDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseUpdateDto;
import ec.edu.ucuenca.mspasarelapagos.service.CouponCourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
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
@RequestMapping("/couponCourse")
public class CouponCourseController {

    private final CouponCourseService couponCourseService;

    @PostMapping("/createCouponCourse/")
    public ResponseEntity<CouponCourseDto> createCouponCourse(@Valid @RequestBody CouponCourseCreateDto couponCourse) {
        CouponCourseDto newCouponCourse = couponCourseService.createCouponCourse(couponCourse);
        return ResponseEntity.ok().body(newCouponCourse);
    }

    @PutMapping("/updateCouponCourse/")
    public ResponseEntity<CouponCourseDto> updateCouponCourse(@Valid @RequestBody CouponCourseUpdateDto couponCourseUpdate) {
        CouponCourseDto newCouponCourse = couponCourseService.updateCouponCourse(couponCourseUpdate);
        return ResponseEntity.ok().body(newCouponCourse);
    }

    @GetMapping("/listCouponCourse/{idCoupon}")
    public ResponseEntity<List<CouponCourseListDto>> listCouponCourseByCoupon(@PathVariable Long idCoupon) {
        List<CouponCourseListDto> listCouponCourse = couponCourseService.listCouponCourseByCoupon(idCoupon);
        return ResponseEntity.ok().body(listCouponCourse);
    }
}
