package ec.edu.ucuenca.mspasarelapagos.common.mapper.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.EnrollmentMapper;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ApiResDto;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Mapper implement for the entity Enrollment and its DTO ApiResDto.
 * @author mayra.llanos
 * @version 1.0
 */
@Component
public class EnrollmentMapperImpl implements EnrollmentMapper {

    /**
     * Method to convert the entity Enrollment to the DTO ApiResDto.
     * @param apiRes ApiResDto object.
     * @return Long idFaculty of the entity Enrollment.
     */
    @Override
    public Long entityTo(ApiResDto apiRes) {
        Long idFacultad=null;
        if (apiRes.getObjeto()!=null){
            ObjectMapper objectMapper = new ObjectMapper();
            List<LinkedHashMap<String, Object>> resultList = objectMapper.convertValue(
                    apiRes.getObjeto(), new TypeReference<List<LinkedHashMap<String, Object>>>() {
                    }
            );
            for (Map<String, Object> res : resultList) {
                idFacultad = Long.parseLong(res.get("idFacultad").toString());
            }
        }
        return idFacultad;
    }
}
