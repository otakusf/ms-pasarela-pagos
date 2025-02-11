package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.NaturalPersonDetailDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PersonDataInformationDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import org.mapstruct.*;

@Mapper
public interface PersonDataInformationMapper {
    PersonDataInformationMapper INSTANCE = Mappers.getMapper(PersonDataInformationMapper.class);

    @Mapping(target = "names", expression = "java(combineNames(naturalPersonDetailDTO.getFirstName(), naturalPersonDetailDTO.getSecondName()))")
    @Mapping(target = "lastNames", expression = "java(combineLastNames(naturalPersonDetailDTO.getFirstLastName(), naturalPersonDetailDTO.getSecondLastName()))")
    @Mapping(source = "identification", target = "identification")
    PersonDataInformationDTO getPersonDataInformation(NaturalPersonDetailDTO naturalPersonDetailDTO);

    default String combineNames(String firstName, String secondName) {
        if (firstName == null && secondName == null)
            return "";
        if (firstName == null)
            return secondName;
        if (secondName == null)
            return firstName;
        return firstName + " " + secondName;
    }

    default String combineLastNames(String firstLastName, String secondLastName) {
        if (firstLastName == null && secondLastName == null)
            return "";
        if (firstLastName == null)
            return secondLastName;
        if (secondLastName == null)
            return firstLastName;
        return firstLastName + " " + secondLastName;
    }
}
