package ec.edu.ucuenca.mspasarelapagos.comunication;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import ec.edu.ucuenca.mspasarelapagos.config.FeignLogginConfig;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PayphoneConfirmationResDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PayphoneTransactionDTO;

/**
 * Class PayphoneCom by generate communication with plataform payphone
 * 
 * @author jonnathan.valdez
 * @version 1.0
 */
@FeignClient(value = "payphone", url = "${confirmacionUrl}", configuration = FeignLogginConfig.class)
public interface PayphoneCom {

    /**
     * Method confirmTransaction by confirm transaction
     * 
     * @param token   this is token for authentication
     * @param request this is object with data of transaction
     * @return String with response of system payphone
     */
    @PostMapping("/Confirm")
    PayphoneConfirmationResDTO confirmTransaction(
            @RequestHeader("Authorization") String payphonToken,
            @RequestBody PayphoneTransactionDTO request);
}
