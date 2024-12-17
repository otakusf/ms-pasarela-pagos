package ec.edu.ucuenca.mspasarelapagos.comunication;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CourseOfferDTO;


/**
 * Class WebCom by generate communication with system Web
 * @author lourdes.guamanr
 * @version 1.0
 */
@FeignClient(
        value = "msWeb",
        url = "${msWeb}"
)
public interface WebCom {
    @GetMapping("/{course_id}")
    CourseOfferDTO sendCourse(@PathVariable("course_id") String course_id);
}