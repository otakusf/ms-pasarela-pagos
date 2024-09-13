package ec.edu.ucuenca.mspasarelapagos.comunication;

import ec.edu.ucuenca.mspasarelapagos.config.PersonComFeignConfig;
import ec.edu.ucuenca.mspasarelapagos.model.dto.NaturalPersonDetailDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        value = "personas",
        url = "${msPersonasUrl}",
        configuration = PersonComFeignConfig.class
)
public interface PersonCom {
    @GetMapping("naturalPerson/findDetailDTOByIdentification/{identificacion}")
    NaturalPersonDetailDTO searchNaturalPersonByIdentification(@PathVariable("identificacion") String identificacion);
}