package ec.edu.ucuenca.mspasarelapagos.comunication;

import ec.edu.ucuenca.mspasarelapagos.model.dto.ApiResDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(
        value = "matricula",
        url = "${msMatriculaUrl}"
)
public interface EnrollmentCom {
   /* @GetMapping("estructuraCurricularXEstudiante/estadoEstructuraCurricularUcuencaId/unidad/0/estudiante/{idStudent}")
    public ApiResDto getFacultyCareer(@PathVariable(value = "idStudent") Long idStudent, @RequestHeader(value = "token")String token);*/
   @GetMapping("estructuraCurricularXEstudiante/recuperaEstructurasCursaEstudiante/{idStudent}")
   public ApiResDto getDataStudent(@PathVariable(value = "idStudent") Long idStudent, @RequestHeader(value = "token")String token);

   @PostMapping("/registroPersonaEducacionContinua/generarMatriculaEducacionContinua")
    public ApiResDto generateEnrollmentAndBill(@RequestHeader(value = "token")String token);
}
