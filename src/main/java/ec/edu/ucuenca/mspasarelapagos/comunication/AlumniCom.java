package ec.edu.ucuenca.mspasarelapagos.comunication;

import ec.edu.ucuenca.mspasarelapagos.model.dto.ApiResDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(
        value = "alumni",
        url = "${msAlumniUrl}"
)
public interface AlumniCom {
    @GetMapping("datosAlumni/buscarPorIdentificacion/{identification}")
    public ApiResDto getDataAlumni(@PathVariable("identification") String identification,
                                   @RequestHeader(value = "token")String token);
}
