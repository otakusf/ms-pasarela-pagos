package ec.edu.ucuenca.mspasarelapagos.comunication;

import ec.edu.ucuenca.mspasarelapagos.model.dto.NaturalPersonDetailDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.StudentDTO;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Class PersonCom by generate communication with system Person
 * 
 * @author jonnathan.valdez
 * @version 1.0
 */
@FeignClient(value = "personas", url = "${msPersonasUrl}")
public interface PersonCom {
    /**
     * Method searchNaturalPersonByIdentification by search natural person by
     * identification
     * 
     * @param identificacion this is identification of natural person for search
     * @return NaturalPersonDetailDTO with dto response of endpoint
     */
    @GetMapping("naturalPerson/findDetailDTOByIdentification/{identificacion}")
    NaturalPersonDetailDTO searchNaturalPersonByIdentification(@PathVariable("identificacion") String identificacion);

    @GetMapping("student/findByIdentification/{identificacion}")
    StudentDTO searchStudentByIdentification(@PathVariable("identificacion") String identificacion);
}
