package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CreateSubOriginDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.OriginDto;

/**
 * Class service to Origin
 * 
 * @author mayra.llanos
 * @version 1.0
 */
public interface SubOriginService {
    /**
     * Method to create an Origin
     * 
     * @param origin the data transfer object containing the information to create
     *               an Origin
     * @return OriginDto the created Origin
     */
    public OriginDto createSubOrigin(Long originId, CreateSubOriginDTO subOriginDTO);

}
