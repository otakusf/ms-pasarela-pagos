package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentReportDetailDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PlataformPayEntity;

/**
 * Class service to Payphone
 * 
 * @author jonnathan.valdez
 * @version 1.0
 */
public interface PaymentReportDetailService {

    boolean supports(PlataformPayEntity platform);

    PaymentReportDetailDTO fetchDetails(PaymentOrderEntity order);

}
