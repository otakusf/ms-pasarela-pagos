package ec.edu.ucuenca.mspasarelapagos.service;

import java.util.List;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CreateEmailConfigDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CreateSubOriginDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.SubOriginDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.SubOriginEmailConfigDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.SubOriginEmailDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.UpdateSubOriginDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.UpdateSubOriginEmailConfigDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.UpdateSubOriginEmailDTO;

/**
 * Class service to Origin
 * 
 * @author david.penafiel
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
    public SubOriginDTO createSubOrigin(Long originId, CreateSubOriginDTO subOriginDTO);

    public SubOriginDTO deleteSubOrigin(Long originId, Long subOriginId);

    public SubOriginDTO updateSubOrigin(Long originId, Long subOriginId, UpdateSubOriginDTO updateDTO);

    public List<SubOriginDTO> getSubOrigins(Long originId);

    public SubOriginEmailDTO addEmail(Long originId, Long subOriginId, SubOriginEmailDTO email);

    public List<SubOriginEmailDTO> addEmailList(Long originId, Long subOriginId, List<SubOriginEmailDTO> email);

    public SubOriginEmailDTO deleteEmail(Long originId, Long subOriginId, Long emailId);

    public SubOriginEmailDTO updateEmail(Long originId, Long subOriginId, Long emailId,
            UpdateSubOriginEmailDTO updateDTO);

    public List<SubOriginEmailDTO> updateEmailList(Long originId, Long subOriginId,
            List<SubOriginEmailDTO> updateDTOList);

    public List<SubOriginEmailDTO> getSubOriginEmails(Long originId, Long subOriginId);

    public SubOriginEmailConfigDTO addEmailConfig(Long originId, Long subOriginId,
            CreateEmailConfigDTO emailConfigDTO);

    public List<SubOriginEmailConfigDTO> addEmailConfigList(Long originId, Long subOriginId,
            List<CreateEmailConfigDTO> email);

    public SubOriginEmailConfigDTO deleteEmailConfig(Long originId, Long subOriginId, Long configId);

    public SubOriginEmailConfigDTO updateEmailConfig(Long originId, Long subOriginId, Long configId,
            UpdateSubOriginEmailConfigDTO updateDTO);

    public List<SubOriginEmailConfigDTO> updateEmailConfigList(Long originId, Long subOriginId,
            List<SubOriginEmailConfigDTO> updateDTOList);

    public List<SubOriginEmailConfigDTO> getSubOriginEmailConfigs(Long originId, Long subOriginId);

}
