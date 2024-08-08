package ec.edu.ucuenca.mspasarelapagos.controller;


import ec.edu.ucuenca.mspasarelapagos.model.domain.PlataformPay;
import ec.edu.ucuenca.mspasarelapagos.service.PlataformPayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/platformPay")
public class PlataformPayController {

    private final PlataformPayService plataformPayService;

    @PostMapping("/createPlataformPay/")
    public ResponseEntity<PlataformPay> createPlataformPay(@RequestBody PlataformPay plataformPay) {
        PlataformPay newPlataformPay = plataformPayService.createPlataformPay(plataformPay);
        return ResponseEntity.ok().body(newPlataformPay);
    }
}
