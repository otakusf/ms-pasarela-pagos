package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseListDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCourseUpdateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ProductVirtualKeyBodyDTO;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.ProductVirtualKeyBody;
import ec.edu.ucuenca.mspasarelapagos.service.CouponCourseService;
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
import java.util.Map;

/**
 * Class Coupon course controller by different process crud by coupon course
 * 
 * @author jonnathan.valdez, mayra.llanos
 * @version 1.0.0
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/couponCourse")
public class CouponCourseController {

    private final CouponCourseService couponCourseService;

    /**
     * Method that creates coupon course by object coupon course create
     * 
     * @param couponCourse that object coupon course create
     * @return coupon course
     */
    @PostMapping("/createCouponCourse")
    public ResponseEntity<CouponCourseDto> createCouponCourse(@Valid @RequestBody CouponCourseCreateDto couponCourse) {
        CouponCourseDto newCouponCourse = couponCourseService.createCouponCourse(couponCourse);
        return ResponseEntity.ok().body(newCouponCourse);
    }

    // Declaring configType as a requestParam is just to enforce it as notNull
    @DeleteMapping("/deleteCouponCourse/{idCoupon}")
    public ResponseEntity<CouponCourseDto> deleteCouponCourse(@PathVariable Long idCoupon,
            @RequestParam("configType") @NotNull String configType,
            @RequestParam("idOrigin") @NotNull Long idOrigin,
            @RequestParam ProductVirtualKeyBodyDTO keyBody) {

        // keyBody.remove("idOrigin");
        CouponCourseDto oldCouponCourse = couponCourseService.deleteCouponCourse(idCoupon, idOrigin, keyBody);
        return ResponseEntity.ok().body(oldCouponCourse);
    }

    /**
     * Method that updates coupon course by object coupon course update
     * 
     * @param couponCourseUpdate that object coupon course update
     * @return coupon course
     */
    @PutMapping("/updateCouponCourse")
    public ResponseEntity<CouponCourseDto> updateCouponCourse(
            @Valid @RequestBody CouponCourseUpdateDto couponCourseUpdate) {
        CouponCourseDto newCouponCourse = couponCourseService.updateCouponCourse(couponCourseUpdate);
        return ResponseEntity.ok().body(newCouponCourse);
    }

    /**
     * Method that lists coupon course find by coupon id
     * 
     * @param idCoupon
     * @return list coupon course
     */
    @GetMapping("/listCouponCourse/{idCoupon}")
    public ResponseEntity<List<CouponCourseListDto>> listCouponCourseByCoupon(@PathVariable Long idCoupon) {
        List<CouponCourseListDto> listCouponCourse = couponCourseService.listCouponCourseByCoupon(idCoupon);
        return ResponseEntity.ok().body(listCouponCourse);
    }
}
