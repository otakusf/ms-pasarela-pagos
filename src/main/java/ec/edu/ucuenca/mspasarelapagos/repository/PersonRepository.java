package ec.edu.ucuenca.mspasarelapagos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import ec.edu.ucuenca.mspasarelapagos.model.entity.PersonEntity;

import java.util.Optional;

public interface PersonRepository extends JpaRepository<PersonEntity,Long> {

    @Query("SELECT f FROM PersonEntity f " +
            "WHERE f.nombre = 'jose' "
    )
    Optional<PersonEntity> findOneByName();
}
