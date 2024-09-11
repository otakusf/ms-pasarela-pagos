package ec.edu.ucuenca.mspasarelapagos.comunication;

import ec.edu.ucuenca.mspasarelapagos.config.AlfrescoComFeignConfig;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ResponseAlfrescoDto;
import feign.Headers;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

@FeignClient(
        value = "alfresco",
        url = "${msAlfrescoUrl}",
        configuration = AlfrescoComFeignConfig.class
)
public interface AlfrescoCom {

    /*@PostMapping("/documentos/cargar_archivo/")
    ResponseAlfrescoDto uploadImage(@RequestBody MultiPart multipart);
    @PostMapping("/documentos/cargar_archivo/")
    @Multipart
    ResponseAlfrescoDto uploadImage(
            @RequestPart("file") MultipartFile file,
            @RequestPart("carpeta") String jsonFile);*/

    @PostMapping(value = "/documentos/cargar_archivo/", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Headers("Content-Type: multipart/form-data")
    ResponseAlfrescoDto uploadImage(@RequestPart("file") MultipartFile file, @RequestPart("carpeta") String carpeta );
}
