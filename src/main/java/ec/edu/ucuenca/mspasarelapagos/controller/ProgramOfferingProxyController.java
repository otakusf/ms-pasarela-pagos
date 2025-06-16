package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.service.ProgramOfferingProxyService;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.dto.ContinuingEducationCourse;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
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
        List<ContinuingEducationCourse> continuingEducationCourses = programOfferingProxyService.activeCRN(term, crn);
        return ResponseEntity.ok().body(continuingEducationCourses);
    }

}
