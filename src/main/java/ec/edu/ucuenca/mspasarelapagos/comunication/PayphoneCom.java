package ec.edu.ucuenca.mspasarelapagos.comunication;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PlataformPayDto;
/**
 * Class PayphoneCom by generate communication with plataform payphone
 * @author jonnathan.valdez
 * @version 1.0
 */
@FeignClient(
    value = "payphone", 
    url = "${confirmacionPayphone}"
)
public interface PayphoneCom {
    /**
     * Method confirmTransaction by confirm transaction
     * @param token this is token for authentication
     * @param request this is object with data of transaction
     * @return String with response of system payphone
     */
    @PostMapping("/Confirm")
    String confirmTransaction(
        @RequestHeader("Authorization") String token,
        @RequestBody PlataformPayDto request
    );
}
