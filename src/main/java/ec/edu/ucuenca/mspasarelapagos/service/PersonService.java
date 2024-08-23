package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.common.mapper.PersonEntityMapper;
import ec.edu.ucuenca.mspasarelapagos.comunication.PersonCom;
import ec.edu.ucuenca.mspasarelapagos.model.domain.Person;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PersonEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.PersonRepository;
import io.micrometer.common.lang.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PersonService {

    private final PersonRepository personRepository;
    private final PersonEntityMapper personEntityMapper;
    private final PersonCom personCom;

    @NonNull
    public Person getPersons() {
        Optional<PersonEntity> responsePersonOptional = personRepository.findOneByName();
        var responsePerson = new PersonEntity();
        if (responsePersonOptional.isPresent()) {
            responsePerson = responsePersonOptional.get();
        }
        return personEntityMapper.entityTo(responsePerson);
    }
}
