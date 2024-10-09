package ec.edu.ucuenca.mspasarelapagos.controller;


import ec.edu.ucuenca.mspasarelapagos.model.dto.PlataformPayDto;
import ec.edu.ucuenca.mspasarelapagos.service.PlataformPayService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/platformPay")
public class PlataformPayController {

    private final PlataformPayService plataformPayService;

    @PostMapping("/createPlataformPay/")
    public ResponseEntity<PlataformPayDto> createPlataformPay(@Valid @RequestBody PlataformPayDto plataformPay) {
        PlataformPayDto newPlataformPay = plataformPayService.createPlataformPay(plataformPay);
        return ResponseEntity.ok().body(newPlataformPay);
    }
}
