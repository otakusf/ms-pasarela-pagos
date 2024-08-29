package ec.edu.ucuenca.mspasarelapagos.comunication;

import ec.edu.ucuenca.ucperson.models.NaturalPerson;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(value = "personas", url = "$msPersonasUrl")
public interface PersonCom {
    @GetMapping("naturalPerson/findByIdentification/{identificacion}")
    NaturalPerson searchIdentificationByPriority(@PathVariable("identification") String identification, @RequestHeader(value = "token")String token);
}
