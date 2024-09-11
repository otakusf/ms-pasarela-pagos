package ec.edu.ucuenca.mspasarelapagos.comunication;

import ec.edu.ucuenca.mspasarelapagos.config.AlfrescoComFeignConfig;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ResponseAlfrescoDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.multipart.MultipartFile;

@FeignClient(
        value = "alfresco",
        url = "${msAlfrescoUrl}",
        configuration = AlfrescoComFeignConfig.class
)
public interface AlfrescoCom {
    @PostMapping("/documentos/cargar_archivo/")
    ResponseAlfrescoDto uploadImage(@RequestBody MultipartFile multipartFile);
}
