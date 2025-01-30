package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PersonDataInformationDTO;
import ec.edu.ucuenca.mspasarelapagos.model.enums.IdentificationTypeDTO;

public interface PersonService {
    PersonDataInformationDTO getPersonDataInformation(String identification, IdentificationTypeDTO type);
}
