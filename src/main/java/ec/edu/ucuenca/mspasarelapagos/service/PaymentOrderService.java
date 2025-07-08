package ec.edu.ucuenca.mspasarelapagos.service;

import java.io.IOException;
import java.util.Date;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CreatePayentOrderDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.OnAppelPaymentOrderDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderCompleteDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderStatusDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderTransferPendingDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentTransferDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.RejectPaymentOrderDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentOrderStatus;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.payphone.dto.PayphoneTransactionDTO;

import ec.edu.ucuenca.util.exception.UCuencaException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

public interface PaymentOrderService {
        PaymentOrderDto createPaymentOrder(CreatePayentOrderDTO paymentOrder);

        PaymentOrderEntity createPaymentOrderPacificoBank(List<PaymentEntity> payments, String id,
                        String identification,
                        String notificationEmail);

        PaymentOrderStatusDTO getStatusPaymentOrderByPublicCode(String publicCode);

        PaymentOrderEntity getPaymentOrderByPublicCode(String publicCode);

        PaymentOrderEntity getPaymentOrderById(Long paymentOrderId);

        PaymentOrderDto getPaymentDtoOrderByPublicCode(String publicCode);

        PaymentOrderDto getPaymentDtoOrderById(Long paymentOrderId);

        List<PaymentOrderDto> findPaymentOrderByContinuingEducation(String identification);

        PaymentOrderDto findPaymentOrderContinuingEducationByPaymentId(Long paymentId);

        PaymentOrderDto paymentOrderTransferPending(PaymentOrderTransferPendingDto paymentOrderTransferPendingDto,
                        PaymentTransferDto paymentTransferDto);

        PaymentOrderDto changeTypePlataformPay(Long idPaymentOrder, Long idTypePlataformPay);

        PaymentOrderDto completePaymentOrder(PaymentOrderCompleteDto paymentCompleteDto) throws UCuencaException;

        PaymentOrderDto completePayphonePaymentOrder(PayphoneTransactionDTO payphoneTransactionDTO)
                        throws UCuencaException;

        PaymentOrderDto rejectPaymentOrder(RejectPaymentOrderDto rejectPayment);

        PaymentOrderDto cancelPaymentOrder(Long idPaymentOrder);

        PaymentOrderDto onAppelPaymentOrder(OnAppelPaymentOrderDto onAppelPaymentOrderDto);

        PaymentOrderDto setAppealUnderReview(Long idPaymentOrder, MultipartFile fileImage);

        List<PaymentOrderDto> listAllPaymentOrderByIdentification(String identification);

        List<PaymentOrderDto> listAllPaymentOrderByIdentificationAndStatus(String identification,
                        PaymentOrderStatus status);

        List<PaymentOrderDto> listAllPaymentOrderByStatus(PaymentOrderStatus status);

        List<PaymentOrderDto> listAllPaymentOrderByDayRange(Date start, Date end);

        List<PaymentOrderDto> listAllPaymentOrderByDayRangeAndStatus(Date start, Date end,
                        List<PaymentOrderStatus> status,
                        Long originId);

        List<PaymentOrderDto> listAllPaymentOrderByDayRangeAndIdentification(Date start, Date end,
                        String identification);

        List<PaymentOrderDto> listAllPaymentOrderByDayRangeAndIdentificationAndStatus(Date start, Date end,
                        String identification, PaymentOrderStatus status);

        List<PaymentOrderDto> listAllPaymentOrderByDayRangeAndStatusAndTypePlataformPay(Date start, Date end,
                        PaymentOrderStatus status, Long idTypePlataformPay);

        List<PaymentOrderDto> listAllPaymentOrderByDayRangeAndIdentificationAndStatusAndTypePlataformPay(Date start,
                        Date end, String identification, PaymentOrderStatus status, Long idTypePlataformPay);

        byte[] generateExcelReport(List<String> paymentStatus,
                        Long idPlatform,
                        Date startDate,
                        Date endDate,
                        Long originId,
                        String type,
                        boolean includeJSON) throws IOException;
}
