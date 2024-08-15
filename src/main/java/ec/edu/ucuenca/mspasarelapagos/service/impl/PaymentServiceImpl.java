package ec.edu.ucuenca.mspasarelapagos.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PaymentMapper;
import ec.edu.ucuenca.mspasarelapagos.model.domain.Payment;
import ec.edu.ucuenca.mspasarelapagos.model.entity.OriginEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentStatusEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PlataformPayEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.OriginRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentStatusRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PlataformPayRepository;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentService;
import ec.edu.ucuenca.util.exception.UCuencaException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jvnet.hk2.annotations.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;


@RequiredArgsConstructor
@Slf4j
@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentStatusRepository paymentStatusRepository;
    private final PlataformPayRepository plataformPayRepository;
    private final OriginRepository originRepository;
    private final PaymentMapper paymentMapper;

    @Override
    public Payment createPayment(String paymentJson) {
        try {
            DatosSession datosSession=new DatosSession();
            ObjectMapper objectMapper = new ObjectMapper();
            Map<String,Object> paymentMap = objectMapper.readValue(paymentJson, Map.class);
            PaymentStatusEntity paymentStatusEntity=paymentStatusRepository.findByIdPaymentStatus(Long.parseLong(paymentMap.get("status").toString()));
            PlataformPayEntity plataformPayEntity=plataformPayRepository.findByIdPlataformPay(Long.parseLong(paymentMap.get("plataform").toString()));
            OriginEntity originEntity=originRepository.findByIdOrigin(Long.parseLong(paymentMap.get("origin").toString()));
            Payment paymentNew=paymentMapper.entityTo(paymentRepository.save(setPaymentNew(paymentMap.get("personId").toString(), paymentStatusEntity, plataformPayEntity, originEntity, BigDecimal.valueOf((Integer) paymentMap.get("amount")), BigDecimal.valueOf((Integer) paymentMap.get("discountAmount")), BigDecimal.valueOf((Integer) paymentMap.get("totalAmount")), LocalDateTime.parse(paymentMap.get("vigent").toString()), datosSession.recuperaUsuario() )));
            log.info("SUCCESS CREATE PAYMENT WITH ID : "+paymentNew.getIdPayment());
            return paymentNew;
        }catch (UCuencaException e){
            throw new RuntimeException(e);
        }catch (JsonMappingException e) {
            throw new RuntimeException(e);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Payment> ListAllPaymentsLastOneDay(String idPerson) {
        List<PaymentEntity> listPaymentEntity=paymentRepository.ListAllPaymentOneDay(idPerson);
        List<Payment> listPayment= new ArrayList<>();
        for (PaymentEntity paymentEntity : listPaymentEntity) {
            listPayment.add(paymentMapper.entityTo(paymentEntity));
        }
        return listPayment;
    }

    @Override
    public Payment deletePayment(Long idPayment) {
        try {
            DatosSession datosSession=new DatosSession();
            PaymentEntity paymentEntity=paymentRepository.findByIdPayment(idPayment);
            paymentEntity.setEstaActivo("N");
            paymentEntity.setFechaActualizacion(new Date());
            paymentEntity.setUsuarioActualizacion(datosSession.recuperaUsuario());
            Payment paymentNew=paymentMapper.entityTo(paymentRepository.save(paymentEntity));
            log.info("SUCCESS UPDATE PAYMENT WITH ID : "+paymentNew.getIdPayment());
            return paymentNew;
        }catch (UCuencaException e){
            throw new RuntimeException(e);
        }
    }


    //Complementary methods to be able to reduce the number of linear in all methods

    public PaymentEntity setPaymentNew(String personId,PaymentStatusEntity paymentStatusEntity,PlataformPayEntity plataformPayEntity,OriginEntity originEntity,BigDecimal amount,BigDecimal discountAmount,BigDecimal totalAmount,LocalDateTime vigent,String usuario){
        PaymentEntity paymentEntity = new PaymentEntity();
        paymentEntity.setPersonId(personId);
        paymentEntity.setPaymentStatus(paymentStatusEntity);
        paymentEntity.setPlataformPay(plataformPayEntity);
        paymentEntity.setOrigin(originEntity);
        paymentEntity.setOriginalAmount(amount);
        paymentEntity.setTotalDiscountAmount(discountAmount);
        paymentEntity.setTotalAmount(totalAmount);
        paymentEntity.setVigent(vigent);
        paymentEntity.setFechaCreacion(new Date());
        paymentEntity.setUsuarioCreacion(usuario);
        paymentEntity.setEstaActivo("S");
        return paymentEntity;
    }
}
