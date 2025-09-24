package ec.edu.ucuenca.mspasarelapagos.model.interfaces;

import java.time.LocalDateTime;

public interface EnrollmentProjection {
        String getBannerId();

        String getProgram();

        String getLevelCode();

        LocalDateTime getEnrollmentDate();

        LocalDateTime getTransactionDate();

        String getStudentIdentification();

        String getCardIdentification();

        String getCardName();

        String getCrn();

        String getVoucher();

        String getAuthorizationCode();

        Long getGatewayOrderId();

        String getPaymentMethod();
}