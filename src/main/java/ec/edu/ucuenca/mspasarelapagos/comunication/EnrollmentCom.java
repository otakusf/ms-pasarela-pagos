package ec.edu.ucuenca.mspasarelapagos.comunication;

import ec.edu.ucuenca.mspasarelapagos.model.dto.ApiResDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * Class EnrollmentCom by generate communication with system Enrollment
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@FeignClient(value = "matricula", url = "${msMatriculaUrl}")
public interface EnrollmentCom {
    /**
     * Method getDataStudent by get data student
     * 
     * @param idStudent, id of student to get data
     * @param token      this is token for authentication
     * @return ApiResDto with response of endpoint
     */
    @GetMapping("estructuraCurricularXEstudiante/recuperaEstructurasCursaEstudiante/{idStudent}")
    public ApiResDto getDataStudent(@PathVariable(value = "idStudent") Long idStudent,
            @RequestHeader(value = "token") String token);

    /**
     * Method generateEnrollmentAndBill by generate enrollment and bill
     * 
     * @param token this is token for authentication
     * @return ApiResDto with response of endpoint
     */
    @PostMapping("/registroPersonaEducacionContinua/generarMatriculaEducacionContinua")
    public ApiResDto generateEnrollmentAndBill(@RequestHeader(value = "token") String token);
}
