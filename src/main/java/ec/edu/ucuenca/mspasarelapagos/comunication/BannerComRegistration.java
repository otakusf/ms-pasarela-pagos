package ec.edu.ucuenca.mspasarelapagos.comunication;

import ec.edu.ucuenca.mspasarelapagos.config.NovaRegistrationAuthFeignConfig;
import ec.edu.ucuenca.mspasarelapagos.model.dto.StudentRegistrationDTO;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Class AlumniCom by generate communication with system Alumni
 * 
 * @author mayra.llanos @version 1.0
 */
@FeignClient(value = "bannerRegistration", url = "https://componentes.ucuenca.edu.ec", configuration = NovaRegistrationAuthFeignConfig.class)
public interface BannerComRegistration {
    /**
     * 
     */
    @GetMapping("SZWSLBHD/faculty_student")
    public List<StudentRegistrationDTO> fetchAllCurrentStudentsWithRegistration();

}
