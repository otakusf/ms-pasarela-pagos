package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PaymentTransferMapper;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PaymentCouponMapper;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentCouponDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentTransferDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BankAccountEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponCourseEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentCouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentTransferEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.BannerCountryCode;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentStatus;
import ec.edu.ucuenca.mspasarelapagos.repository.BankAccountRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.CouponCourseRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.CouponRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentTransferRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentRepository;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentCouponService;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentTransferService;
import ec.edu.ucuenca.util.exception.UCuencaException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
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
    private final PaymentRepository paymentRepository;
    private final BankAccountRepository bankRepository;
    private final PaymentTransferMapper paymentTransferMapper;

    /**
     * Method that create payment coupon
     * 
     * @param idPayment
     * @param idCoupon
     * @return payment coupon
     */
    @Override
    public PaymentTransferDto createPaymentTransfer(PaymentTransferDto paymentTransferDto) {

        PaymentTransferEntity paymentTransferEntity = paymentTransferMapper.toEntity(paymentTransferDto);
        PaymentEntity paymentEntity = paymentRepository.findByIdPayment(paymentTransferDto.getPaymentId());

        if (paymentEntity == null) {
            log.error("400: PAYMENT NOT FOUND");
            throw new PasarelaPagosException("PAYMENT NOT FOUND", HttpStatus.BAD_REQUEST);
        }

        // Id 1 is for transfers, if the platform is not a transfer then we should
        // reject the request
        if (paymentEntity.getPlataformPay().getIdPlataformPay() != 1) {
            log.error("400: PAYMENT PLATFORM NOT TRANSFER");
            throw new PasarelaPagosException("PAYMENT PLATFORM NOT TRANSFER", HttpStatus.BAD_REQUEST);
        }

        BankAccountEntity bankEntity = bankRepository.findById(paymentTransferDto.getBankAccountId()).orElse(null);

        if (bankEntity == null) {
            log.error("400: BANK-ACCOUNT NOT FOUND");
            throw new PasarelaPagosException("BANK-ACCOUNT NOT FOUND", HttpStatus.BAD_REQUEST);
        }

        try {
            DatosSession datosSession = new DatosSession();

            paymentTransferEntity.setFechaCreacion(new Date());
            paymentTransferEntity.setUsuarioCreacion(datosSession.recuperaUsuario());
            paymentTransferEntity.setPayment(paymentEntity);
            paymentTransferEntity.setBank(bankEntity);
            paymentTransferEntity = paymentTransferRepository.save(paymentTransferEntity);

            return paymentTransferMapper.entityTo(paymentTransferEntity);
        } catch (UCuencaException e) {
            log.error("UCUENCA EXCEPTION... yeah, that");
            throw new PasarelaPagosException("UCUENCA EXCEPTION", HttpStatus.FORBIDDEN);
        }

    }

    /**
     * Method that find coupon by id payment
     * 
     * @param idPayment
     * @return Coupon dto
     */
    @Override
    public PaymentTransferDto findPaymentTransferByIdPayment(Long idPayment) {
        PaymentTransferEntity paymentTransferEntity = paymentTransferRepository
                .findPaymentTransferByIdPayment(idPayment);
        if (paymentTransferEntity == null) {
            log.error("404: PAYMENT-TRANSFER NOT FOUND");
            throw new PasarelaPagosException("PAYMENT-TRANSFER NOT FOUND", HttpStatus.NOT_FOUND);
        }

        return paymentTransferMapper.entityTo(paymentTransferEntity);
    }

}
