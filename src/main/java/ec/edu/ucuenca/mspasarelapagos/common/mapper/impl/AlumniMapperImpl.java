package ec.edu.ucuenca.mspasarelapagos.common.mapper.impl;

import ec.edu.ucuenca.mspasarelapagos.common.mapper.AlumniMapper;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ApiResDto;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Mapper implement for the entity Alumni and its DTO ApiResDto.
 * @author mayra.llanos
 * @version 1.0
 */
@Component
public class AlumniMapperImpl implements AlumniMapper {
    /**
     * Method to convert the object response to the entity Alumni
     * @param apiRes the object response
     * @return Long with the idDatosAlumni that return in object response
     */
    @Override
    public Long entityTo(ApiResDto apiRes) {
        if (apiRes.getObjeto()!=null){
            LinkedHashMap<String, Object> resultLinked= (LinkedHashMap<String, Object>) apiRes.getObjeto();
            List<Map<String, Object>> result = new ArrayList<>();
            result.add(resultLinked);
            Long idDatosAlumni=null;
            for (Map<String, Object> res : result) {
                idDatosAlumni = Long.parseLong(res.get("idDatosAlumni").toString());
            }
            return idDatosAlumni;
        }
        return null;
    }
}
