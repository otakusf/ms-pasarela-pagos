package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.domain.Origin;
import ec.edu.ucuenca.mspasarelapagos.service.OriginService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/origin")
public class OriginController {

    private final OriginService originService;

    @PostMapping("/createOrigin/")
    public ResponseEntity<Origin> createPayment(@RequestBody Origin origin) {
        Origin newOrigin = originService.createOrigin(origin);
        return ResponseEntity.ok().body(newOrigin);
    }

}
