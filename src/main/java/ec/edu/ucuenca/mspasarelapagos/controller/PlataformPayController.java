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

/**
 * Class plataform pay controller by create new data plataform
 * @author mayra.llanos
 * @version 1.0.0
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/platformPay")
public class PlataformPayController {

    private final PlataformPayService plataformPayService;

    /**
     * Method that creates plataform pay
     * @param plataformPay, object that contains the data to be created
     * @return ResponseEntity<PlataformPayDto>, new plataform pay created
     */
    @PostMapping("/createPlataformPay/")
    public ResponseEntity<PlataformPayDto> createPlataformPay(@Valid @RequestBody PlataformPayDto plataformPay) {
        PlataformPayDto newPlataformPay = plataformPayService.createPlataformPay(plataformPay);
        return ResponseEntity.ok().body(newPlataformPay);
    }
}
