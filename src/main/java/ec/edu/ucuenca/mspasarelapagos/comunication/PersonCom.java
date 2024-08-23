package ec.edu.ucuenca.mspasarelapagos.comunication;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(value = "personas", url = "$msPersonasUrl")
public interface PersonCom {
/*
    @GetMapping("persona/buscarIdPersonaIdentificacionAndTipoClase/{identificacion}/{clasePersona}")
    public ApiRes buscarPersonaPorIdentificacionAndClase(@PathVariable("identificacion") String identificacion,
                                                         @PathVariable("clasePersona") String clasePersona, @RequestHeader(value = "token")String token);

    @PostMapping("persona/listarPersonaBasicaDTOPorIdsUcuencaid")
    public ApiRes listarPersonaBasicaDTOPorIds(@RequestBody List<Long> ids,
                                               @RequestHeader(value = "token") String token);*/

    @GetMapping("persona/buscarPorIdentificacionPorPrioridad/{identificacion}")
    public ApiRes searchIdentificationByPriority(@PathVariable("identification") String identification,@RequestHeader(value = "token")String token);

}
