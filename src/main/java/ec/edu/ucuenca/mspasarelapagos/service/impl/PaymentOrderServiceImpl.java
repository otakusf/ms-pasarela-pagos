package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.comunication.AlfrescoCom;
import ec.edu.ucuenca.mspasarelapagos.model.dto.*;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BillDataEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentTransferEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentOrderStatus;
import ec.edu.ucuenca.mspasarelapagos.repository.BillDataRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentOrderRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentTransferRepository;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentOrderService;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentOrderServiceImpl implements PaymentOrderService {
    private final PaymentOrderRepository paymentOrderRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentService paymentService;
    private final PaymentTransferRepository paymentTransferRepository;
    private final BillDataRepository billDataRepository;
    private final AlfrescoCom alfrescoCom;

    @Value("${code_file_alfresco}")
    private String code_file_alfresco;


    @Override
    @Transactional
    public PaymentOrderEntity createPaymentOrder(CreatePayentOrderDTO paymentOrder) {
        return createPaymentOrderInternal(
                paymentRepository.findAllById(paymentOrder.getPaymentIds()),
                UUID.randomUUID().toString(),
                paymentOrder.getIdentification(),
                PaymentOrderStatus.PENDING,
                "Orden de pago creada por el sistema para Educación Continua",
                paymentOrder.getNotificationEmail()
        );
    }

    @Override
    @Transactional
    public PaymentOrderEntity createPaymentOrderPacificoBank(List<PaymentEntity> payments, String id,
                                                             String identification, String notificationEmail) {
        return createPaymentOrderInternal(payments, id, identification,PaymentOrderStatus.COMPLETED,
                "Pago realizado por Pacifico Bank", notificationEmail);
    }


    private PaymentOrderEntity createPaymentOrderInternal(List<PaymentEntity> payments, String publicCode,
                                                          String identification, PaymentOrderStatus status,
                                                          String observation, String notificationEmail
    ) {
        if (payments.isEmpty()) {
            throw new IllegalStateException("The payments list is empty.");
        }

        // Calcular el monto total de los pagos
        BigDecimal totalAmount = calculateTotalAmount(payments);

        // Obtener la fecha más antigua de los pagos
        LocalDateTime oldestDate = findOldestPaymentDate(payments)
                .orElseThrow(() -> new IllegalStateException("No valid payment date found in the payments list"));

        // Crear y configurar la entidad PaymentOrderEntity
        PaymentOrderEntity paymentOrderEntity = buildPaymentOrder(publicCode, identification, payments,
                totalAmount, oldestDate, status, observation, notificationEmail);

        // Guardar la orden de pago junto con los pagos (cascade si está configurado)
        paymentOrderEntity = paymentOrderRepository.save(paymentOrderEntity);

        // Asignar la orden de pago a cada PaymentEntity y evitar múltiples escrituras
        PaymentOrderEntity finalPaymentOrderEntity = paymentOrderEntity;
        payments.forEach(payment -> payment.setPaymentOrder(finalPaymentOrderEntity));
        paymentRepository.saveAll(payments); // Guardar todos los payments en una sola operación

        return paymentOrderEntity;
    }


    private Optional<LocalDateTime> findOldestPaymentDate(List<PaymentEntity> payments) {
        return payments.stream()
                .map(PaymentEntity::getVigent)
                .filter(Objects::nonNull) // Filtrar fechas nulas
                .min(LocalDateTime::compareTo);
    }

    private BigDecimal calculateTotalAmount(List<PaymentEntity> payments) {
        return payments.stream()
                .map(PaymentEntity::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private PaymentOrderEntity buildPaymentOrder(String id, String identification, List<PaymentEntity> payments,
                                                 BigDecimal totalAmount, LocalDateTime oldestDate,
                                                 PaymentOrderStatus status, String observation,
                                                 String notificationEmail) {
        PaymentOrderEntity paymentOrder = new PaymentOrderEntity();
        paymentOrder.setPublicCode(id);
        paymentOrder.setIdentification(identification);
        paymentOrder.setPayments(payments);
        paymentOrder.setTotalAmount(totalAmount);
        paymentOrder.setValidUntil(oldestDate);
        paymentOrder.setPaymentOrderStatus(status);
        paymentOrder.setObservation(observation);
        paymentOrder.setFechaCreacion(new Date());
        paymentOrder.setUsuarioCreacion("usuarioSinAuditoria");
        paymentOrder.setDateCompleted(LocalDateTime.now());
        paymentOrder.setNotificationEmail(notificationEmail);
        return paymentOrder;
    }

    @Override
    public PaymentOrderStatusDTO getStatusPaymentOrderByPublicCode(String publicCode) {
        return paymentOrderRepository.findByPublicCode(publicCode)
                .map(order -> new PaymentOrderStatusDTO(order.getPublicCode(), order.getPaymentOrderStatus()))
                .orElseThrow(() -> new EntityNotFoundException("Payment Order not found with publicCode: " + publicCode));
    }

    @Override
    public PaymentOrderEntity getPaymentOrderByPublicCode(String paymentOrderId) {
        return paymentOrderRepository.findByPublicCode(paymentOrderId)
                .orElseThrow(() -> new EntityNotFoundException("Payment Order not found with publicCode: " + paymentOrderId));
    }

    @Override
    public List<PaymentOrderEntity> getPaymentOrderByContinuingEducation(String identification) {
        return paymentOrderRepository.findAllWithPaymentsOnlyContinuingEducation(identification);
    }

    @Override
    @Transactional
    public PaymentOrderEntity paymentOrderTransferPending(PaymentOrderTransferPendingDto dto) {
        PaymentTransferEntity paymentTransfer = paymentTransferRepository
                .findPaymentTransferByIdPayment(dto.getIdPaymentOrder())
                .orElseThrow(() -> {
                    log.error("Payment Transfer not found with idPaymentOrder: {}", dto.getIdPaymentOrder());
                    return new EntityNotFoundException("Payment Transfer not found with idPaymentOrder: " + dto.getIdPaymentOrder());
                });

        PaymentOrderEntity paymentOrder = paymentTransfer.getPaymentOrder();
        if (paymentOrder == null) {
            log.error("Payment Order not found for Payment Transfer ID: {}", dto.getIdPaymentOrder());
            throw new EntityNotFoundException("Payment Order not found for Payment Transfer ID: " + dto.getIdPaymentOrder());
        }

        BillDataEntity billData = Optional.ofNullable(billDataRepository.findByIdPaymentOrder(dto.getIdPaymentOrder()))
                .orElseThrow(() -> {
                    log.error("Bill Data not found for Payment Order ID: {}", dto.getIdPaymentOrder());
                    return new EntityNotFoundException("Bill Data not found for Payment Order ID: " + dto.getIdPaymentOrder());
                });

        // Verificar si el estado ya es "REVIEW"
        if (!paymentOrder.getPaymentOrderStatus().equals(PaymentOrderStatus.REVIEW)) {
            actualizarEstadoYSubirImagen(paymentOrder, paymentTransfer, dto);
        }

        // Procesar pagos asociados al pedido
        if (paymentOrder.getPayments() != null && !paymentOrder.getPayments().isEmpty()) {
            procesarPagos(paymentOrder, billData);
        }

        return paymentOrder;
    }

    /**
     * Método auxiliar para actualizar el estado del pago y subir la imagen a Alfresco.
     */
    private void actualizarEstadoYSubirImagen(PaymentOrderEntity paymentOrder, PaymentTransferEntity paymentTransfer, PaymentOrderTransferPendingDto dto) {
        try {
            JSONObject jsonToSend = new JSONObject();
            jsonToSend.put("codigoCarpetaPadre", code_file_alfresco);
            jsonToSend.put("nombreCarpetaHijo", paymentOrder.getIdentification());

            MultipartFile multipartFile = dto.getFileImage();
            ResponseAlfrescoDto responseAlfrescoDto = alfrescoCom.uploadImage(multipartFile, jsonToSend.toString());

            // Actualizar datos en la orden de pago
            paymentOrder.setFechaActualizacion(new Date());
            paymentOrder.setUsuarioActualizacion(obtenerUsuarioSesion());

            // Asociar imagen y cambiar estado
            paymentTransfer.setImageId(responseAlfrescoDto.getId());
            paymentOrder.setPaymentOrderStatus(PaymentOrderStatus.REVIEW);
        } catch (Exception e) {
            log.error("Error al actualizar estado y subir imagen: {}", e.getMessage(), e);
            throw new RuntimeException("Error al actualizar estado y subir imagen", e);
        }
    }

    /**
     * Método auxiliar para procesar pagos de la orden.
     */
    private void procesarPagos(PaymentOrderEntity paymentOrder, BillDataEntity billData) {
        for (PaymentEntity payment : paymentOrder.getPayments()) {
            paymentService.TransferPaymentPending(
                    payment,
                    billData.getEmail(),
                    billData.getFirstName() + " " + billData.getLastName()
            );
        }
    }

    /**
     * Método auxiliar para obtener el usuario de sesión.
     */
    private String obtenerUsuarioSesion() {
        try {
            DatosSession datosSession = new DatosSession();
            return datosSession.recuperaUsuario();
        } catch (Exception e) {
            log.error("Error al recuperar usuario de sesión: {}", e.getMessage(), e);
            throw new RuntimeException("Error al recuperar usuario de sesión", e);
        }
    }

}
