package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.NaturalPersonDetailDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PersonDataInformationDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface PersonDataInformationMapper {
    // Instancia del mapper
    PersonDataInformationMapper INSTANCE = Mappers.getMapper(PersonDataInformationMapper.class);

    // Definir el mapeo
    @Mapping(source = "firstName", target = "names")
    @Mapping(source = "firstLastName", target = "lastNames")
    @Mapping(source = "identification", target = "identification")
    PersonDataInformationDTO getPersonDataInformation(NaturalPersonDetailDTO naturalPersonDetailDTO);
}
