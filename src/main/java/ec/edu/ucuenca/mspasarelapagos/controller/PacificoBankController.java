package ec.edu.ucuenca.mspasarelapagos.controller;


import ec.edu.ucuenca.mspasarelapagos.service.PacificoBankService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Class Pacifico Bank controller by different process by comunnication with pacifico bank
 *
 * @author jonnathan.valdez
 * @version 1.0.0
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/pacificoBank")
public class PacificoBankController {
    private final PacificoBankService pacificoBankService;


}
