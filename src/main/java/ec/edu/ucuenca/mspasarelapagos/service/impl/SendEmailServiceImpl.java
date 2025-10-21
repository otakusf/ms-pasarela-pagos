package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentStatus;
import ec.edu.ucuenca.mspasarelapagos.service.SendEmailService;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.apiGmail.ApiGmailCom;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.apiGmail.DatosRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class SendEmailServiceImpl implements SendEmailService {

    @Autowired
    private ApiGmailCom emailCom;

    @Value("${linkAdministrator}")
    private String linkAdministrator;

    @Value("${linkPaymentFindUser}")
    private String linkFindUser;

    private static final String SUPPORT_MESSAGE_TEMPLATE = "<table border=\"0\" style=\"border-collapse: collapse; width: 100%; background-color:#002856; color: #ffffff; font-family: Arial, sans-serif;\">\n"
            +
            "\t<tbody>\n" +
            "\t<tr>\n" +
            "\t\t<td style=\"width: 100%; text-align: center; padding: 20px;\">\n" +
            "\t\t\t<h3 style=\"color: #ffffff; font-family: Arial, sans-serif; font-weight: bold;\"> UNIVERSIDAD DE CUENCA</h3>\n"
            +
            "\t\t</td>\n" +
            "\t</tr>\n" +
            "\t</tbody>\n" +
            "</table>\n" +
            "<div style=\"padding: 20px; font-family: Arial, sans-serif; color: #333333;\">\n" +
            "\t<p>Estimado(a):</p>\n" +
            "\t<p><strong>{estimado_tag}</strong></p>\n" +
            "\t<p>{mensaje_principal}</p>\n" +
            "\t<p>A continuación, se encuentra la información correspondiente:</p>\n" +
            "\t<p>{product_detal}</p>\n" +
            "\t<p><em>Este es un correo generado y enviado automáticamente por el sistema pasarela de pagos. Por favor, no responda a este mensaje.</em></p>\n"
            +
            "\t<br>\n" +
            "\t<p>Atentamente,</p>\n" +
            "\t<p><strong>Universidad de Cuenca</strong></p>\n" +
            "</div>\n" +
            "<hr style=\"border: 0; border-top: 1px solid #cccccc; margin: 20px 0;\">\n";

    /*
     * HTML template for sending emails, with tags to replace
     */
    private static final String EMAIL_TEMPLATE = "<table border=\"0\" style=\"border-collapse: collapse; width: 100%; background-color:#002856; color: #ffffff; font-family: Arial, sans-serif;\">\n"
            +
            "\t<tbody>\n" +
            "\t<tr>\n" +
            "\t\t<td style=\"width: 100%; text-align: center; padding: 20px;\">\n" +
            "\t\t\t<h3 style=\"color: #ffffff; font-family: Arial, sans-serif; font-weight: bold;\"> UNIVERSIDAD DE CUENCA</h3>\n"
            +
            "\t\t</td>\n" +
            "\t</tr>\n" +
            "\t</tbody>\n" +
            "</table>\n" +
            "<div style=\"padding: 20px; font-family: Arial, sans-serif; color: #333333;\">\n" +
            "\t<p>Estimado(a):</p>\n" +
            "\t<p><strong>{estimado_tag}</strong></p>\n" +
            "\t<p>{mensaje_principal}</p>\n" +
            "\t<p>A continuación, se encuentra la información correspondiente:</p>\n" +
            "\t<p><strong>Número de identificación: </strong>{identification_tag} </p>\n" +
            "\t<p><em>Este es un correo generado y enviado automáticamente por el sistema pasarela de pagos. Por favor, no responda a este mensaje.</em></p>\n"
            +
            "\t<br>\n" +
            "\t<p>Atentamente,</p>\n" +
            "\t<p><strong>Universidad de Cuenca</strong></p>\n" +
            "</div>\n" +
            "<hr style=\"border: 0; border-top: 1px solid #cccccc; margin: 20px 0;\">\n";

    /*
     * Send an email to the user with the payment status
     */
    private String sendEmail(String issue, String name, List<String> email, PaymentStatus status, BigDecimal value,
            String plataforPayment, String courseName, String mainMessage, String additionalMessage, String idPayment,
            String identification, LocalDate date, String productCode) {
        DatosRequest emailRequestDto = new DatosRequest();
        String content = EMAIL_TEMPLATE;

        String StatusTag;
        String colorStatus;
        switch (status) {
            case COMPLETED:
                StatusTag = "APROBADO";
                colorStatus = "#00854d";
                break;
            case REVIEW:
                StatusTag = "REVISIÓN";
                colorStatus = "#0A56AE";
                break;
            case PENDING:
                StatusTag = "PENDIENTE";
                colorStatus = "#525c5a";
                break;
            case REJECTED:
                StatusTag = "RECHAZADO";
                colorStatus = "#A51008";
                break;
            case REVERSED:
                StatusTag = "REVERSADO";
                colorStatus = "#FFA500";
                break;
            case ON_APPEAL:
                StatusTag = "EN APELACIÓN";
                colorStatus = "#FFD700";
                break;
            default:
                return "Error al enviar el correo: Estado de pago no válido";
        }

        // Format date
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        // Format the date
        String formattedDate = date.format(formatter);

        // Reemplazar los tags en el contenido
        content = content.replace("{estimado_tag}", name.toUpperCase());
        content = content.replace("{estado_tag}",
                "<span style=\"color:" + colorStatus + ";\">" + StatusTag + "</span>");
        content = content.replace("{codigo_transaccion}", idPayment);
        content = content.replace("{valor_tag}", value.toString());
        content = content.replace("{plataformPayment_tag}", plataforPayment.toUpperCase());
        content = content.replace("{course_tag}", courseName);
        content = content.replace("{mensaje_principal}", mainMessage);
        content = content.replace("{mensaje_adicional}", additionalMessage);
        content = content.replace("{identification_tag}", identification);
        content = content.replace("{date_tag}", formattedDate);
        content = content.replace("{product_code}", productCode);

        // Crear la solicitud de correo
        emailRequestDto.setAsunto(issue);
        emailRequestDto.setContenido(content);
        emailRequestDto.setDestinatarios(email);

        try {
            // Enviar el correo utilizando el cliente Feign
            emailCom.enviarCorreo(emailRequestDto);
            return "Correo enviado exitosamente";
        } catch (Exception e) {
            System.err.println("Error al enviar el correo: " + e.getMessage());
            return "Error al enviar el correo: " + e.getMessage();
        }
    }

    private String sendSupportEmail(String issue, String name, List<String> email, String mainMessage, LocalDate date,
            String productDetail) {
        DatosRequest emailRequestDto = new DatosRequest();
        String content = SUPPORT_MESSAGE_TEMPLATE;

        // Format date
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        // Format the date
        String formattedDate = date.format(formatter);

        // Reemplazar los tags en el contenido
        content = content.replace("{estimado_tag}", name.toUpperCase());
        content = content.replace("{mensaje_principal}", mainMessage);
        content = content.replace("{product_detal}", productDetail);
        content = content.replace("{date_tag}", formattedDate);

        // Crear la solicitud de correo
        emailRequestDto.setAsunto(issue);
        emailRequestDto.setContenido(content);
        emailRequestDto.setDestinatarios(email);

        try {
            // Enviar el correo utilizando el cliente Feign
            emailCom.enviarCorreo(emailRequestDto);
            return "Correo enviado exitosamente";
        } catch (Exception e) {
            System.err.println("Error al enviar el correo: " + e.getMessage());
            return "Error al enviar el correo: " + e.getMessage();
        }
    }

    /*
     * Send an email to the user when the payment status is completed
     */
    @Override
    public String sendEmail(String name, List<String> email, PaymentStatus status, BigDecimal value,
            String plataforPayment, String courseName, Long idPayment, String identification, LocalDate date,
            String productCode) {
        String mainMessage = "Le damos una cordial bienvenida a la comunidad UCUENCA. Nos complace informarle que su pago ha sido registrado exitosamente.";
        String additionalMessage = "Recuerde: La información adjunta es personal e intransferible. Por favor, no la comparta con terceros.";
        return sendEmail("Pago registrado exitosamente", name, email, status, value, plataforPayment, courseName,
                mainMessage, additionalMessage, idPayment.toString(), identification, date, productCode);
    }

    @Override
    public String sendCompleteEmail(String name, List<String> email, PaymentStatus status, BigDecimal value,
            String plataforPayment, String courseName, Long idPayment, String identification, LocalDate date,
            String productCode) {
        String mainMessage = "Le damos una cordial bienvenida a la comunidad UCUENCA. Nos complace informarle que su pago ha sido completado exitosamente.";
        String additionalMessage = "Recuerde: La información adjunta es personal e intransferible. Por favor, no la comparta con terceros.";
        return sendEmail("Pago completado exitosamente", name, email, status, value, plataforPayment, courseName,
                mainMessage, additionalMessage, idPayment.toString(), identification, date, productCode);
    }

    /*
     * Send an email to the user when the payment status is rejected
     */
    @Override
    public String sendEmailReject(String name, List<String> email, PaymentStatus status, BigDecimal value,
            String plataforPayment, String observation, Long idPayment, String courseName, String identification,
            LocalDate date, String product_code) {
        String mainMessage = "Lamentamos informarle que su pago ha sido rechazado.";
        String additionalMessage = "Observaciones de rechazo: " + observation;
        return sendEmail("Su pago ha sido rechazado", name, email, status, value, plataforPayment, courseName,
                mainMessage, additionalMessage, idPayment.toString(), identification, date, product_code);
    }

    @Override
    public String sendEmailOnAppel(String name, List<String> email, PaymentStatus estado, BigDecimal valor,
            String plataforPayment, String courseName, Long idPayment, String identification,
            LocalDate date, String productCode, String observation) {
        String mainMessage = "Su pago ha sido puesto en apelación. Tiene un lapso de 24 horas para volver a subir el comprobante de pago <a href=\""
                + linkFindUser + "\">aquí</a>.";
        String additionalMessage = "La observación de la apelación es la siguiente: " + observation;
        return sendEmail("Pago en apelación", name, email, estado, valor, plataforPayment, courseName,
                mainMessage, additionalMessage, idPayment.toString(), identification, date, productCode);
    }

    @Override
    public String sendEmailReversed(String name, List<String> email, PaymentStatus estado, BigDecimal valor,
            String plataforPayment, String courseName, Long idPayment, String identification, LocalDate date,
            String productCode, String observation) {
        String mainMessage = "Lamentamos informarle que su pago ha sido reversado.";
        String additionalMessage = "Observaciones de reverso: " + observation;
        return sendEmail("Pago reversado", name, email, estado, valor, plataforPayment, courseName, mainMessage,
                additionalMessage, idPayment.toString(), identification, date, productCode);
    }

    /*
     * Email the user when the payment order status is reversed
     */

    /*
     * Send an email to the user when the payment status is pending
     */
    @Override
    public String sendEmailAdministrator(List<String> email, PaymentStatus status, BigDecimal value, String nameClient,
            String plataforPayment, String courseName, Long idPayment, String clientIdentification, LocalDate date,
            String product_code) {
        String mainMessage = "Tiene una revisión pendiente por comprobar, por favor, validar la misma.";
        String additionalMessage = "Para revisar las evidencias presentadas, puede dirigirse <a href=\""
                + linkAdministrator + "\">aquí</a>.";
        return sendEmail("Pago en estado Revisión", nameClient, email, status, value, plataforPayment, courseName,
                mainMessage, additionalMessage, idPayment.toString(), clientIdentification, date, product_code);
    }

    /*
     * Send an email to the supplier when the payment status is completed.
     */
    @Override
    public String sendEmailSuppliers(List<String> email, PaymentStatus status, BigDecimal value, String nameClient,
            String plataforPayment, String courseName, Long idPayment, String clientIdentification, LocalDate date,
            String product_code) {
        String mainMessage = "Se ha acreditado una nueva transacción a su dependencia.";
        String additionalMessage = "Recuerde: La información adjunta es personal e intransferible. Por favor, no la comparta con terceros.";
        return sendEmail("Pago generado exitosamente a su dependencia", nameClient, email, status, value,
                plataforPayment, courseName, mainMessage, additionalMessage, idPayment.toString(), clientIdentification,
                date, product_code);
    }

    @Override
    public String sendEventBreakEmail(List<String> email, String nameClient, LocalDate date,
            Map<String, Object> productMessageDetail) {

        String mainMessage = "Se informa que debido a fallos repeditos en el post-procesamiento de pagos, la pasarela ha pausado automáticamente los pagos del siguiente detalle.";
        StringBuilder sb = new StringBuilder();

        for (String key : productMessageDetail.keySet()) {
            sb.append(String.format("<strong>%s</strong>: ", key));
            sb.append(String.format("%s<br>", productMessageDetail.get(key)));
        }

        return sendSupportEmail("Pagos pausados automátiocamente", nameClient, email, mainMessage, date, sb.toString());
    }

}
