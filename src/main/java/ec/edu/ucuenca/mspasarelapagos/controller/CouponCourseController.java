package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseDto;
import ec.edu.ucuenca.mspasarelapagos.service.CouponCourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;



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

    @GetMapping("/validCupon")
    public ResponseEntity<?> getMethodName(
        @RequestParam Long courseId, 
        @RequestParam Long couponId
    ) {
        return new ResponseEntity<>(null);
    }
    
}
