package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.common.util.GenericResponse;
import ec.edu.ucuenca.mspasarelapagos.model.domain.Person;
import ec.edu.ucuenca.mspasarelapagos.service.PersonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/person")
public class PersonController {

    private final PersonService personService;

    @GetMapping("/list")
    public ResponseEntity<GenericResponse<Person>> getPersons() {
//        log.info("|--> Start get persons");
//        final var response = GenericResponse.<Person>builder()
//                .success(Boolean.TRUE)
//                .message("Get person successfully!")
//                .data(personService.getPersons())
//                .build();
        return ResponseEntity.ok().body(null);
    }

}
