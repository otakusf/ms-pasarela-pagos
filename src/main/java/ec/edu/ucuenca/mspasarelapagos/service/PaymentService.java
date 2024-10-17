package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentCompleteDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentTransferPendingDto;

import java.time.LocalDateTime;
import java.util.List;

public interface PaymentService {

    public PaymentDto createPendingPayment(PaymentCreateDto paymentCreate);

    public PaymentDto completePayment(PaymentCompleteDto paymentCompleteDto);

    public PaymentDto changeTypePlataformPay(Long idPayment, Long idTypePlataformPay);

    public PaymentDto TransferPaymentPending(PaymentTransferPendingDto paymentTransferPendingDto);

    public List<PaymentDto> ListAllPaymentPendingByIdentification(String identification);

    public List<PaymentDto> ListAllPaymentsLastOneDay(String identification);

    public List<PaymentDto> ListAllPaymentsLastOneDayByStatus(String identification, String nameStatusPayment);

    public List<PaymentDto> ListAllPaymentsByDayRange(LocalDateTime firstDate,LocalDateTime secondDate);

    public List<PaymentDto> ListAllPaymentsByCurrentDay();

    public PaymentDto deletePayment(Long idPayment);

}
