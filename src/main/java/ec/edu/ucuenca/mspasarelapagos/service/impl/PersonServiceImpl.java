package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.mapper.PersonDataInformationMapper;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PersonNotFoundException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PersonDataInformationDTO;
import ec.edu.ucuenca.mspasarelapagos.model.enums.IdentificationTypeDTO;
import ec.edu.ucuenca.mspasarelapagos.service.PersonService;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.newPerson.NewPersonCom;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.newPerson.dto.BannerDataInformationDTO;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PersonServiceImpl implements PersonService {
    private final NewPersonCom personCom;
    private final PersonDataInformationMapper personDataInformationMapper;

    @Value("${intercomToken}")
    private String token;

    @Override
    public PersonDataInformationDTO getPersonDataInformation(String identification, IdentificationTypeDTO type) {
        return switch (type) {
            case IDENTIFICACION ->
                Optional.ofNullable(personCom.searchNaturalPersonDetailByIdentification(identification, token))
                        .map(personDataInformationMapper::getPersonDataInformation)
                        .orElseThrow(() -> new PersonNotFoundException(
                                "Person not found for the given identification: " + identification));
            case BANNER_ID -> {
                BannerDataInformationDTO bannerData = personCom.searchNaturalPersonByBannerId(identification,
                        token);
                if (bannerData == null) {
                    throw new PersonNotFoundException("Person not found for the given banner ID: " + identification);
                }
                String personIdentification = bannerData.getIdentification();
                if (personIdentification == null || personIdentification.isEmpty()) {
                    throw new PersonNotFoundException(
                            "Person found, but identification is missing for banner ID: " + identification);
                }
                yield Optional
                        .ofNullable(
                                personCom.searchNaturalPersonDetailByIdentification(personIdentification, token))
                        .map(personDataInformationMapper::getPersonDataInformation)
                        .orElseThrow(() -> new PersonNotFoundException(
                                "Person not found for the given identification derived from banner ID: "
                                        + identification));
            }
        };
    }
}
