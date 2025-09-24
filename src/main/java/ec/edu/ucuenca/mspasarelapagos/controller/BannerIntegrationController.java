
package ec.edu.ucuenca.mspasarelapagos.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ec.edu.ucuenca.mspasarelapagos.model.dto.ContinuingEducationIntegrationDTO;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.EnrollmentProjection;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.EnrollmentStatusProjection;
import ec.edu.ucuenca.mspasarelapagos.service.BannerService;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.dto.ECBannerResDto;
import ec.edu.ucuenca.util.exception.UCuencaException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/banner-integration")
@RequiredArgsConstructor
public class BannerIntegrationController {

    private final BannerService bannerService;

    @PostMapping("/retry-enrollment")
    public ResponseEntity<ECBannerResDto> retryContinuingEducationBannerEnrollment(
            @Valid @RequestBody ContinuingEducationIntegrationDTO body) throws UCuencaException {
        ECBannerResDto res = bannerService.retryEducationEnrollment(body.getPaymentOrderId());
        return ResponseEntity.ok().body(res);
    }

    @GetMapping("/enrollment-summary")
    public ResponseEntity<List<EnrollmentProjection>> fetchEnrollmentSummary(
            @RequestParam(name = "id", required = false) List<String> ids,
            @RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate initEnrollmentDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate endEnrollmentDate)
            throws UCuencaException {
        return ResponseEntity.ok()
                .body(bannerService.fetchEnrollmentSummary(ids, initEnrollmentDate, endEnrollmentDate));
    }

    @GetMapping("/enrollment-status")
    public ResponseEntity<List<EnrollmentStatusProjection>> fetchEnrollmentStatus(
            @RequestParam(name = "id", required = false) List<Long> ids) {
        return ResponseEntity.ok().body(bannerService.fetchEnrollmentStatus(ids));
    }

}
