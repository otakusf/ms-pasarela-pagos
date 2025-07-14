package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.service.DataFakerService;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/faker")
public class DataFakerController {

    private final DataFakerService dataFakerService;

    public DataFakerController(DataFakerService dataFakerService) {
        this.dataFakerService = dataFakerService;
    }

    @PostMapping("/transactions")
    public String generateFakeTransactions(@RequestParam(defaultValue = "10") int count) {
        dataFakerService.generateAndSaveFakeTransactions(count);
        return "Generated " + count + " fake transactions successfully";
    }

    @GetMapping("/test")
    public String testEndpoint() {
        return "Data Faker Service is working!";
    }
}
