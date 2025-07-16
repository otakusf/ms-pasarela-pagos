package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.OriginDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.UpdateOriginDto;

/**
 * Class service to Origin
 * 
 * @author mayra.llanos
 * @version 1.0
 */
public interface OriginService {
    /**
     * Method to create an Origin
     * 
     * @param origin the data transfer object containing the information to create
     *               an Origin
     * @return OriginDto the created Origin
     */
    OriginDto createOrigin(OriginDto origin);

    OriginDto getOrigin(Long originId);

    OriginDto getOriginByUnitId(Long unitId);

    OriginDto updateOrigin(Long originId, UpdateOriginDto origin);

}
