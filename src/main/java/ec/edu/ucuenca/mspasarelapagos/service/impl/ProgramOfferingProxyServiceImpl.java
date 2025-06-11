package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import ec.edu.ucuenca.mspasarelapagos.service.ProgramOfferingProxyService;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.ComponentsBannerCom;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.dto.ContinuingEducationCourse;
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
public class ProgramOfferingProxyServiceImpl implements ProgramOfferingProxyService {

    private final ComponentsBannerCom bannerCom;

    @Override
    public List<ContinuingEducationCourse> activeCRN(String term, String crn) {

        if (crn != null)
            return this.bannerCom.getCourseByCRN(term, crn);

        return this.bannerCom.getActiveCRN(term);
    }

}
