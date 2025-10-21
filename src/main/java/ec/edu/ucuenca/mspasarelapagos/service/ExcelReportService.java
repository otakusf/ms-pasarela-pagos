package ec.edu.ucuenca.mspasarelapagos.service;

import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Workbook;

import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.newPerson.dto.NaturalPersonDTO;

/**
 * Class service to Origin
 * 
 * @author mayra.llanos
 * @version 1.0
 */
public interface ExcelReportService {
    /**
     * Method to create an Origin
     * 
     * @param origin the data transfer object containing the information to create
     *               an Origin
     * @return OriginDto the created Origin
     */
    Workbook generateReport(List<PaymentOrderEntity> orders, Map<String, NaturalPersonDTO> persons,
            boolean includeJSON);

}
