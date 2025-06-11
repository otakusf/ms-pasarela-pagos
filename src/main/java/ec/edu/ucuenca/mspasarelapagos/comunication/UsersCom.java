package ec.edu.ucuenca.mspasarelapagos.comunication;

import ec.edu.ucuenca.mspasarelapagos.model.dto.UsersDataDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.data.repository.query.Param;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * Class UsersCom by generate communication with system Users Active Directory
 *
 * @author jonnathan.valdez
 * @version 1.0
 */
@FeignClient(value = "users", url = "${msUsersUrl}")
public interface UsersCom {
    @GetMapping("accounts/getUserByPersonalIdentification")
    UsersDataDTO getUserByPersonalIdentification(
            @Param("personalIdentification") String personalIdentification,
            @RequestHeader("token") String token
    );
}
