package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.domain.Payment;

import java.util.List;

public interface PaymentService {

    public Payment createPendingPayment(String payment);

    public Payment completePayment(Long idPayment);

    public List<Payment> ListAllPaymentsLastOneDay(String idPerson, String nameStatusPayment);

    public Payment deletePayment(Long idPayment);
}
