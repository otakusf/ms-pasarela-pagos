package ec.edu.ucuenca.mspasarelapagos.model.interfaces;

public interface EnrollmentStatusProjection {
        String getBannerId();

        String getProgram();

        String getLevelCode();

        String getCrn();

        String getReceiptNo();

        String getPayOrder();

        Integer getStatus();

        Long getGatewayOrderId();

}
