package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.util.Date;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PaymentTransferMapper;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentTransferDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentTransferEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BankAccountEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentTransferRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentOrderRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.BankAccountRepository;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentTransferService;
import ec.edu.ucuenca.util.exception.UCuencaException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * Class service implement for payment coupon
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@Service
@Slf4j
@Transactional
@RequiredArgsConstructor
public class PaymentTransferServiceImpl implements PaymentTransferService {

    private final PaymentTransferRepository paymentTransferRepository;
    private final PaymentOrderRepository paymentOrderRepository;
    private final BankAccountRepository bankRepository;
    private final PaymentTransferMapper paymentTransferMapper;

    /**
     * Method that create payment coupon
     *
     * @return payment coupon
     */
    @Override
    @Transactional
    public PaymentTransferDto createPaymentTransfer(PaymentTransferDto paymentTransferDto) {
        // Convertir DTO a entidad
        PaymentTransferEntity paymentTransferEntity = paymentTransferMapper.toEntity(paymentTransferDto);

        // Buscar la orden de pago
        PaymentOrderEntity paymentOrderEntity = paymentOrderRepository.findById(paymentTransferDto.getPaymentOrderId())
                .orElseThrow(() -> {
                    log.error("400: PAYMENT ORDER NOT FOUND");
                    return new PasarelaPagosException("PAYMENT ORDER NOT FOUND", HttpStatus.BAD_REQUEST);
                });

        // Verificar que la plataforma de pago sea "TRANSFER" (id = 1)
        if (!isTransferPayment(paymentOrderEntity)) {
            log.error("400: PAYMENT PLATFORM NOT TRANSFER");
            throw new PasarelaPagosException("PAYMENT PLATFORM NOT TRANSFER", HttpStatus.BAD_REQUEST);
        }

        // Buscar la cuenta bancaria
        BankAccountEntity bankEntity = bankRepository.findById(paymentTransferDto.getBankAccountId())
                .orElseThrow(() -> {
                    log.error("400: BANK ACCOUNT NOT FOUND");
                    return new PasarelaPagosException("BANK ACCOUNT NOT FOUND", HttpStatus.BAD_REQUEST);
                });

        try {
            DatosSession datosSession = new DatosSession();

            // Configurar datos de creación
            paymentTransferEntity.setFechaCreacion(new Date());
            paymentTransferEntity.setUsuarioCreacion(datosSession.recuperaUsuario());
            paymentTransferEntity.setPaymentOrder(paymentOrderEntity);
            paymentTransferEntity.setBank(bankEntity);

            // Guardar en la base de datos
            paymentTransferEntity = paymentTransferRepository.save(paymentTransferEntity);

            return paymentTransferMapper.entityTo(paymentTransferEntity);
        } catch (UCuencaException e) {
            log.error("UCUENCA EXCEPTION: {}", e.getMessage(), e);
            throw new PasarelaPagosException("UCUENCA EXCEPTION", HttpStatus.FORBIDDEN);
        }
    }

    @Override
    public PaymentTransferEntity createPaymentTransferEntity(PaymentTransferDto paymentTransferDto) {
        // Convertir DTO a entidad
        PaymentTransferEntity paymentTransferEntity = paymentTransferMapper.toEntity(paymentTransferDto);

        // Buscar la orden de pago
        PaymentOrderEntity paymentOrderEntity = paymentOrderRepository.findById(paymentTransferDto.getPaymentOrderId())
                .orElseThrow(() -> {
                    log.error("400: PAYMENT ORDER NOT FOUND");
                    return new PasarelaPagosException("PAYMENT ORDER NOT FOUND", HttpStatus.BAD_REQUEST);
                });

        // Verificar que la plataforma de pago sea "TRANSFER" (id = 1)
        if (!isTransferPayment(paymentOrderEntity)) {
            log.error("400: PAYMENT PLATFORM NOT TRANSFER");
            throw new PasarelaPagosException("PAYMENT PLATFORM NOT TRANSFER", HttpStatus.BAD_REQUEST);
        }

        // Buscar la cuenta bancaria
        BankAccountEntity bankEntity = bankRepository.findById(paymentTransferDto.getBankAccountId())
                .orElseThrow(() -> {
                    log.error("400: BANK ACCOUNT NOT FOUND");
                    return new PasarelaPagosException("BANK ACCOUNT NOT FOUND", HttpStatus.BAD_REQUEST);
                });

        try {
            DatosSession datosSession = new DatosSession();

            // Configurar datos de creación
            paymentTransferEntity.setFechaCreacion(new Date());
            paymentTransferEntity.setUsuarioCreacion(datosSession.recuperaUsuario());
            paymentTransferEntity.setPaymentOrder(paymentOrderEntity);
            paymentTransferEntity.setBank(bankEntity);

            // Guardar en la base de datos
            paymentTransferEntity = paymentTransferRepository.save(paymentTransferEntity);

            return paymentTransferEntity;
        } catch (UCuencaException e) {
            log.error("UCUENCA EXCEPTION: {}", e.getMessage(), e);
            throw new PasarelaPagosException("UCUENCA EXCEPTION", HttpStatus.FORBIDDEN);
        }
    }

    /**
     * Método auxiliar para verificar si el primer pago en la orden de pago
     * pertenece a la plataforma "TRANSFER" (id = 1).
     */
    private boolean isTransferPayment(PaymentOrderEntity paymentOrder) {
        return paymentOrder.getPayments() != null &&
                !paymentOrder.getPayments().isEmpty() &&
                paymentOrder.getPlataformPay().getIdPlataformPay() == 1;
    }

    /**
     * Method that find coupon by id payment
     * 
     * @param idPayment
     * @return Coupon dto
     */
    @Override
    public PaymentTransferDto findPaymentTransferByIdPayment(Long idPayment) {
        return paymentTransferRepository.findPaymentTransferByIdPayment(idPayment)
                .map(paymentTransferMapper::entityTo)
                .orElseThrow(() -> {
                    log.error("404: PAYMENT-TRANSFER NOT FOUND for idPayment: {}", idPayment);
                    return new PasarelaPagosException("PAYMENT-TRANSFER NOT FOUND", HttpStatus.NOT_FOUND);
                });
    }

    @Override
    public String getImageId(Long idPaymentOrder) {
        return paymentTransferRepository.getImageId(idPaymentOrder);
    }
}
