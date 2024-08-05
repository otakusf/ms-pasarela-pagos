package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import org.mapstruct.*;

import ec.edu.ucuenca.mspasarelapagos.model.domain.Person;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PersonEntity;

import java.util.List;

@Mapper(
        componentModel = "spring",
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        builder = @Builder(
                disableBuilder = true
        )
)
public interface PersonEntityMapper {
    @Mapping(source = "idPerson",target = "idPerson")
    PersonEntity toEntity(Person person);

    Person entityTo(PersonEntity personEntity);

    List<Person> lstEntityToLst(List<PersonEntity> personEntity);

    List<PersonEntity> lstToLstEntity(List<Person> person);

}
