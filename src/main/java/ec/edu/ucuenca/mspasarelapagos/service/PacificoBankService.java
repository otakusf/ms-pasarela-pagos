package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CreatePaymentOrderPacificoBankDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderStatusDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PendingPaymentsDTO;

import ec.edu.ucuenca.mspasarelapagos.model.enums.IdentificationTypeDTO;


public interface PacificoBankService {
    PendingPaymentsDTO getPendingPayments(String identification, IdentificationTypeDTO indentificationType);
    PaymentOrderStatusDTO createPaymentOrder(CreatePaymentOrderPacificoBankDTO paymentOrderEntity);
    PaymentOrderStatusDTO getPaymentOrderStatus(String paymentOrderId);
    PaymentOrderStatusDTO reversePaymentOrder(String paymentOrderId, String observation);
}
