package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.StudentRegistrationEntity;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Class repository of plataform pay
 * 
 * @author mayra.llanos
 * @version 1.0
 */
public interface StudentRegistrationRepository extends JpaRepository<StudentRegistrationEntity, String> {
    //
    // Find by cardnumber (exact match)
    Optional<StudentRegistrationEntity> findByCardnumber(String cardnumber);

}
