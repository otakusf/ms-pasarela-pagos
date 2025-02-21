package ec.edu.ucuenca.mspasarelapagos.comunication;

import ec.edu.ucuenca.mspasarelapagos.model.dto.BannerDataInformationDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.NaturalPersonDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.NaturalPersonDetailDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PersonIdentificationDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.StudentDTO;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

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
    NaturalPersonDetailDTO searchNaturalPersonDetailByIdentification(
            @PathVariable("identificacion") String identificacion,
            @RequestHeader("token") String token);

    @GetMapping("naturalPerson/findByIdentification/{identificacion}")
    NaturalPersonDTO searchNaturalPersonByIdentification(@PathVariable("identificacion") String identificacion,
            @RequestHeader("token") String token);

    @GetMapping("student/findByIdentification/{identificacion}")
    List<StudentDTO> searchStudentByIdentification(@PathVariable("identificacion") String identificacion,
            @RequestHeader("token") String token);

    @GetMapping("naturalPerson/findByBannerIdBasicDTO/{bannerId}")
    BannerDataInformationDTO searchNaturalPersonByBannerId(@PathVariable("bannerId") String bannerId,
            @RequestHeader("token") String token);

    @GetMapping("identificationType/findById/{typeId}")
    PersonIdentificationDTO searchIdentificationTypeById(@PathVariable("typeId") Long identificationTypeId,
            @RequestHeader("token") String token);

}
