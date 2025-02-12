package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.*;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentOrderStatus;

import java.time.LocalDateTime;
import java.util.List;

public interface PaymentOrderService {
    PaymentOrderDto createPaymentOrder(CreatePayentOrderDTO paymentOrder);

    PaymentOrderEntity createPaymentOrderPacificoBank(List<PaymentEntity> payments, String id, String identification,
            String notificationEmail);

    PaymentOrderStatusDTO getStatusPaymentOrderByPublicCode(String publicCode);

    PaymentOrderEntity getPaymentOrderByPublicCode(String publicCode);

    PaymentOrderEntity getPaymentOrderById(Long paymentOrderId);

    List<PaymentOrderDto> findPaymentOrderByContinuingEducation(String identification);

    PaymentOrderDto paymentOrderTransferPending(PaymentOrderTransferPendingDto paymentOrderTransferPendingDto, PaymentTransferDto paymentTransferDto);

    PaymentOrderDto changeTypePlataformPay(Long idPaymentOrder, Long idTypePlataformPay);

    PaymentOrderDto completePaymentOrder(PaymentOrderCompleteDto paymentCompleteDto);

    PaymentOrderDto rejectPaymentOrder(RejectPaymentOrderDto rejectPayment);

    PaymentOrderDto cancelPaymentOrder(Long idPaymentOrder);
    PaymentOrderDto onAppelPaymentOrder(OnAppelPaymentOrderDto onAppelPaymentOrderDto);
    List<PaymentOrderDto> listAllPaymentOrderByIdentification(String identification);
    List<PaymentOrderDto> listAllPaymentOrderByIdentificationAndStatus(String identification, PaymentOrderStatus status);
    List<PaymentOrderDto> listAllPaymentOrderByStatus(PaymentOrderStatus status);
    List<PaymentOrderDto> listAllPaymentOrderByDayRange(LocalDateTime start, LocalDateTime end);
    List<PaymentOrderDto> listAllPaymentOrderByDayRangeAndStatus(LocalDateTime start, LocalDateTime end, PaymentOrderStatus status);
    List<PaymentOrderDto> listAllPaymentOrderByDayRangeAndIdentification(LocalDateTime start, LocalDateTime end, String identification);
    List<PaymentOrderDto> listAllPaymentOrderByDayRangeAndIdentificationAndStatus(LocalDateTime start, LocalDateTime end, String identification, PaymentOrderStatus status);
    List<PaymentOrderDto> listAllPaymentOrderByDayRangeAndStatusAndTypePlataformPay(LocalDateTime start, LocalDateTime end, PaymentOrderStatus status, Long idTypePlataformPay);
    List<PaymentOrderDto> listAllPaymentOrderByDayRangeAndIdentificationAndStatusAndTypePlataformPay(LocalDateTime start, LocalDateTime end, String identification, PaymentOrderStatus status, Long idTypePlataformPay);
}
