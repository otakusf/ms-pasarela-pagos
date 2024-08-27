package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.domain.Payment;

import java.util.List;

public interface PaymentService {

    public Payment createPendingPayment(String payment);

    public Payment canceledPayment(String idPerson,Long idPayment);

    public List<Payment> ListAllPaymentsLastOneDay(String idPerson);

    public Payment deletePayment(Long idPayment);
}
