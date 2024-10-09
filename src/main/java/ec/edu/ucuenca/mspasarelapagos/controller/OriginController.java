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

@Service
@RestController
@RequiredArgsConstructor
@RequestMapping("/origin")
public class OriginController {

    private final OriginService originService;

    @PostMapping("/createOrigin/")
    public ResponseEntity<OriginDto> createPayment(@Valid @RequestBody OriginDto origin) {
        OriginDto newOrigin = originService.createOrigin(origin);
        return ResponseEntity.ok().body(newOrigin);
    }

}
