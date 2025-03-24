package ec.edu.ucuenca.mspasarelapagos.comunication;

import ec.edu.ucuenca.mspasarelapagos.config.NovaAuthFeignConfig;
import ec.edu.ucuenca.mspasarelapagos.model.dto.BannerResDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ContinuingEducationCourse;
import ec.edu.ucuenca.mspasarelapagos.model.dto.EnrollmentBannerDto;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Class AlumniCom by generate communication with system Alumni
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@FeignClient(value = "banner", url = "${msBannerUrl}", configuration = NovaAuthFeignConfig.class)
public interface BannerCom {
    /**
     * 
     */
    @PostMapping("SZWSCEDU/integracionEducacionContinua")
    public BannerResDto postContinuingEducationEnrollment(@RequestBody EnrollmentBannerDto enrollmentBannerDto);

    @GetMapping("SZWSCEDU/activeCRN")
    List<ContinuingEducationCourse> getActiveCRN(@RequestParam("term") String term);

    @GetMapping("SZWSCEDU/activeCRN")
    List<ContinuingEducationCourse> getCourseByCRN(@RequestParam("term") String term, @RequestParam("crn") String crn);

}
