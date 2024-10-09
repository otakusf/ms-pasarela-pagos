package ec.edu.ucuenca.mspasarelapagos.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PayphoneTransactionDTO;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/payphone")
public class PayphoneController {
    
    @PostMapping("/confirmTransactionWithPayphone")
    public ResponseEntity<String> confirmTransactionWithPayphone(
            @RequestBody PayphoneTransactionDTO transaction
    ) {
        return null;
    }
}
