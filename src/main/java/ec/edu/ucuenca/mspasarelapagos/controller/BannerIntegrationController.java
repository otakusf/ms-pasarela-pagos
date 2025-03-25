
package ec.edu.ucuenca.mspasarelapagos.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ec.edu.ucuenca.mspasarelapagos.model.dto.BannerResDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ContinuingEducationIntegrationDTO;
import ec.edu.ucuenca.mspasarelapagos.service.BannerService;
import ec.edu.ucuenca.util.exception.UCuencaException;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/banner-integration")
@RequiredArgsConstructor
public class BannerIntegrationController {

    BannerService bannerService;

    // @PostMapping("/continuing-education")
    // public ResponseEntity<BannerResDto> postContinuingEducationBannerEnrollment(
    // @RequestBody ContinuingEducationIntegrationDTO body) throws UCuencaException
    // {
    // BannerResDto res =
    // bannerService.continuingEducationEnrollment(body.getPaymentOrderId());
    // return ResponseEntity.ok().body(res);
    // }

}
