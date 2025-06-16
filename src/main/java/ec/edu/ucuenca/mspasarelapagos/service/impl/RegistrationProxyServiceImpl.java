package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import ec.edu.ucuenca.mspasarelapagos.common.mapper.StudentRegistrationMapper;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.entity.StudentRegistrationEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.StudentRegistrationRepository;
import ec.edu.ucuenca.mspasarelapagos.service.RegistrationProxyService;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.ComponentsBannerCom;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.dto.StudentRegistrationDTO;
import feign.FeignException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Class service to Type coupon
 * 
 * @author jonnathan.valdez
 * @version 1.0
 */

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class RegistrationProxyServiceImpl implements RegistrationProxyService {

    private final ComponentsBannerCom bannerComRegistration;
    private final StudentRegistrationRepository studentRegistrationRepository;
    private final StudentRegistrationMapper studentRegistrationMapper;

    // Future me or someone else. Registration is not the correct term but I noticed
    // a bit late and in theory this wont stay here too much
    @Override
    public StudentRegistrationDTO getStudentRegistration(String identification) {

        StudentRegistrationEntity student = studentRegistrationRepository.findByCardnumber(identification).orElse(null);

        if (student == null)
            throw new PasarelaPagosException("ERROR: ENROLLMENT NOT FOUND FOR ID: " + identification,
                    HttpStatus.NOT_FOUND);

        return studentRegistrationMapper.entityTo(student);

    }

    @Override
    public Boolean refreshRecordsCache() {

        try {
            List<StudentRegistrationEntity> studentRegistrations = bannerComRegistration
                    .fetchAllCurrentStudentsWithRegistration().stream().map(studentRegistrationMapper::toEntity)
                    .toList();

            if (studentRegistrations.size() == 0) {
                log.error("ERROR: NO ENROLLMENT WHERE RETURNED");
                return false;
            }

            studentRegistrationRepository.deleteAll();
            studentRegistrationRepository.saveAll(studentRegistrations);
            return true;

        } catch (FeignException e) {
            log.error(e.toString());
            return false;
        }
    }

}
