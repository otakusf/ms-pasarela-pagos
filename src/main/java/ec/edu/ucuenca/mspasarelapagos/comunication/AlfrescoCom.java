package ec.edu.ucuenca.mspasarelapagos.comunication;

import ec.edu.ucuenca.mspasarelapagos.model.dto.ResponseAlfrescoDto;
import feign.Headers;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
/**
 * Class AlfrescoCom by generate communication with system Alfresco
 * @author mayra.llanos
 * @version 1.0
 */
@FeignClient(
        value = "alfresco",
        url = "${msAlfrescoUrl}"
)
public interface AlfrescoCom {

    /**
     * Method for upload Image or file to system alfresco and generate new id image for idenification
     * @param file this is file for identification transfer
     * @param carpeta this is name folder for save file
     * @return ResponseAlfrescoDto with response of endpoint
     */
    @PostMapping(value = "/documentos/cargar_archivo/", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Headers("Content-Type: multipart/form-data")
    ResponseAlfrescoDto uploadImage(@RequestPart("file") MultipartFile file, @RequestPart("carpeta") String carpeta );
}
