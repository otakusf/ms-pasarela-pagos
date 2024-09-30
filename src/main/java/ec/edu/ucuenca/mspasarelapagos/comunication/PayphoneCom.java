package ec.edu.ucuenca.mspasarelapagos.comunication;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PlataformPayDto;

@FeignClient(
    value = "payphone", 
    url = "${confimacionPayphone}"
)
public interface PayphoneCom {
    @PostMapping("/Confirm")
    String confirmTransaction(
        @RequestHeader("Authorization") String token,
        @RequestBody PlataformPayDto request
    );
}
