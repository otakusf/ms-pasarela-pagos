package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.domain.Origin;
import ec.edu.ucuenca.mspasarelapagos.model.domain.Payment;
import ec.edu.ucuenca.mspasarelapagos.model.entity.OriginEntity;
import ec.edu.ucuenca.mspasarelapagos.service.OriginService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/origin")
public class OriginController {

    private final OriginService originService;

    @PostMapping("/createOrigin/")
    public ResponseEntity<Origin> createPayment(Origin origin) {
        Origin newOrigin = originService.createOrigin(origin);
        return ResponseEntity.ok().body(newOrigin);
    }
}
