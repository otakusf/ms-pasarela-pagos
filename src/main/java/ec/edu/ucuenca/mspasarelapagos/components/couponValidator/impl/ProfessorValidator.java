package ec.edu.ucuenca.mspasarelapagos.components.couponValidator.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import ec.edu.ucuenca.ms_app_ucuenca.dto.Empleado;
import ec.edu.ucuenca.mspasarelapagos.components.couponValidator.CouponValidator;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.as400.As400Com;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.as400.model.EmployeeDataInformation;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProfessorValidator implements CouponValidator {

    private final As400Com as400Com;

    @Value("${as400Token}")
    private String token;

    @Override
    public Long getTypeId() {
        // ID 2 is for alumni coupons
        return 5L;
    } // each implementation identifies its type

    @Override
    public boolean validate(CouponEntity coupon, PaymentEntity payment) {
        log.info("VALIDATING PROFESSOR COUPON: " + coupon.getCode() + " " + "PAYMENT ID - " + payment.getIdPayment());

        try {
            var apiRes = as400Com.getDataServer(payment.getIdentification(), token);

            if (!"OK".equals(apiRes.getStatus()) || apiRes.getObjeto() == null)
                return false;

            EmployeeDataInformation employee = apiRes.getObjeto();

            if (employee.getServidorSGP().getTipoServidorSGP() == null)
                return false;

            String modEmpleo = employee.getServidorSGP().getModalidadEmpleoSGP().getDescripcion();

            // The order is kind of weird but this way the request wont cause an exception
            // if the description for any odd reason is null
            return "ACTIVO".equals(employee.getCodigoEstadoServidor()) &&
                    "DOCENTE".equals(employee.getServidorSGP().getTipoServidorSGP().getDescripcion()) &&
                    ("TITULAR".equals(modEmpleo) ||
                            "CONTRATADO".equals(modEmpleo));

        } catch (FeignException e) {
            return false;
        }

    }
}
