package ec.edu.ucuenca.mspasarelapagos.service;

import java.util.List;

import org.apache.poi.ss.usermodel.Workbook;

import ec.edu.ucuenca.mspasarelapagos.model.dto.NaturalPersonDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;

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
    Workbook generateReport(List<PaymentOrderEntity> orders, List<NaturalPersonDTO> persons);

}
