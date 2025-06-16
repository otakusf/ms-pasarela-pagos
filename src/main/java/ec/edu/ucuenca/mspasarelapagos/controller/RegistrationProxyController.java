package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.service.RegistrationProxyService;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.dto.StudentRegistrationDTO;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Class type coupon controller by different process crud by type coupon
 * 
 * @author mayra.llanos
 * @version 1.0.0
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/SZWSLBHD")
public class RegistrationProxyController {
    private final RegistrationProxyService registrationProxyService;

    @GetMapping("/faculty_student/{identification}")
    public ResponseEntity<StudentRegistrationDTO> getStudentRegistration(@PathVariable String identification) {
        StudentRegistrationDTO registrationDTO = registrationProxyService.getStudentRegistration(identification);
        return ResponseEntity.ok().body(registrationDTO);
    }

    @GetMapping("/refresh")
    public ResponseEntity<Boolean> refreshRegistryCache() {
        Boolean result = registrationProxyService.refreshRecordsCache();
        return ResponseEntity.ok().body(result);
    }

}
