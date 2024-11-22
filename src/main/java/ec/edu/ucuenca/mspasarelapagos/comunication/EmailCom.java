package ec.edu.ucuenca.mspasarelapagos.comunication;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import ec.edu.ucuenca.mspasarelapagos.model.dto.EmailRequestDto;

/**
 * Class EmailCom by generate communication with system ApiGmail
 * @author lourdes.guamanr
 * @version 1.0
 */
@FeignClient(
        value = "apigmail",
        url = "${msApiGmail}"
)
public interface EmailCom {
    @PostMapping("/api/enviarCorreo")
    void enviarCorreo(@RequestBody EmailRequestDto emailRequest);
}