package ec.edu.ucuenca.mspasarelapagos.comunication;

import ec.edu.ucuenca.mspasarelapagos.model.dto.ApiResDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
/**
 * Class AlumniCom by generate communication with system Alumni
 * @author mayra.llanos
 * @version 1.0
 */
@FeignClient(
        value = "alumni",
        url = "${msAlumniUrl}"
)
public interface AlumniCom {
    /**
     * Method for get data alumni by identification
     * @param identification this is identification for search data
     * @param token this is token for authentication
     * @return ApiResDto with response of endpoint
     */
    @GetMapping("datosAlumni/buscarPorIdentificacion/{identification}")
    public ApiResDto getDataAlumni(@PathVariable("identification") String identification,
                                   @RequestHeader(value = "token")String token);
}
