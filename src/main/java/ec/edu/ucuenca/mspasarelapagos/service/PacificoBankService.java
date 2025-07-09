package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CreatePaymentOrderPacificoBankDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderStatusDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PendingPaymentsDTO;

import ec.edu.ucuenca.mspasarelapagos.model.enums.IdentificationTypeDTO;
import ec.edu.ucuenca.util.exception.UCuencaException;


public interface PacificoBankService {
    PendingPaymentsDTO getPendingPayments(String identification, IdentificationTypeDTO indentificationType);
    PaymentOrderStatusDTO createPaymentOrder(CreatePaymentOrderPacificoBankDTO paymentOrderEntity) throws UCuencaException;
    PaymentOrderStatusDTO getPaymentOrderStatus(String paymentOrderId);
    PaymentOrderStatusDTO reversePaymentOrder(String paymentOrderId, String observation);
}
