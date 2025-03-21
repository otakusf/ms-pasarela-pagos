package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.ContinuingEducationCourse;
import ec.edu.ucuenca.mspasarelapagos.model.dto.TypeCouponDto;
import ec.edu.ucuenca.mspasarelapagos.service.ProgramOfferingProxyService;
import ec.edu.ucuenca.mspasarelapagos.service.TypeCouponService;
import feign.Contract;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Class type coupon controller by different process crud by type coupon
 * 
 * @author mayra.llanos
 * @version 1.0.0
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/SZWSCEDU")
public class ProgramOfferingProxyController {
    private final ProgramOfferingProxyService programOfferingProxyService;

    @GetMapping("/activeCRN")
    public ResponseEntity<List<ContinuingEducationCourse>> activeCRN(
            @RequestParam(required = true) String term,
            @RequestParam(required = false) String crn) {
        System.out.println("proxing");
        List<ContinuingEducationCourse> continuingEducationCourses = programOfferingProxyService.activeCRN(term, crn);
        return ResponseEntity.ok().body(continuingEducationCourses);
    }

}
