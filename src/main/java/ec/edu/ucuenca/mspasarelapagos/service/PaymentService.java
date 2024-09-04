package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentDto;

import java.util.List;

public interface PaymentService {

    public PaymentDto createPendingPayment(PaymentCreateDto paymentCreate);

    public PaymentDto completePayment(Long idPayment);

    public List<PaymentDto> ListAllPaymentsLastOneDay(String idPerson, String nameStatusPayment);

    public PaymentDto deletePayment(Long idPayment);
}
