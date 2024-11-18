package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.OriginDto;
import ec.edu.ucuenca.mspasarelapagos.service.OriginService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Class Origin controller by different process crud by origin
 * @author mayra.llanos
 * @version 1.0.0
 */
@Service
@RestController
@RequiredArgsConstructor
@RequestMapping("/origin")
public class OriginController {

    private final OriginService originService;

    /**
     * Method that creates origin by object origin
     * @param origin
     * @return origin
     */
    @PostMapping("/createOrigin/")
    public ResponseEntity<OriginDto> createPayment(@Valid @RequestBody OriginDto origin) {
        OriginDto newOrigin = originService.createOrigin(origin);
        return ResponseEntity.ok().body(newOrigin);
    }

}
