package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.comunication.EmailCom;
import ec.edu.ucuenca.mspasarelapagos.model.dto.EmailRequestDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentStatus;
import ec.edu.ucuenca.mspasarelapagos.service.SendEmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Slf4j
public class SendEmailServiceImpl implements SendEmailService {

    @Autowired
    private EmailCom emailCom;

    @Value("${linkAdministrator}")
    private String linkAdministrator;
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
            "\t<p><strong>Razón de la transacción: </strong>{course_tag} </p>\n" +
            "\t<p><strong>Fecha de transacción: </strong>{date_tag} </p>\n" +
            "\t<p><strong>Forma de pago: </strong>{plataformPayment_tag} </p>\n" +
            "\t<p><strong>Número de referencia: </strong> #00{codigo_transaccion} </p>\n" +
            "\t<p><strong>Código de producto: </strong>{product_code} </p>\n" +
            "\t<p><strong>Estado del pago: </strong>{estado_tag}</p>\n" +
            "\t<p><strong>Valor establecido: ${valor_tag}</strong> </p>\n" +
            "\t<p><strong>{mensaje_adicional}</strong></p>\n" +
            "\t<p><em>Este es un correo generado y enviado automáticamente por el sistema pasarela de pagos. Por favor, no responda a este mensaje.</em></p>\n"
            +
            "\t<br>\n" +
            "\t<p>Atentamente,</p>\n" +
            "\t<p><strong>Universidad de Cuenca</strong></p>\n" +
            "</div>\n" +
            "<hr style=\"border: 0; border-top: 1px solid #cccccc; margin: 20px 0;\">\n";


    private static final String EMAIL_TEMPLATE_BULK = "<table border=\"0\" style=\"border-collapse: collapse; width: 100%; background-color:#002856; color: #ffffff; font-family: Arial, sans-serif;\">\n"
            + "<tbody>\n"
            + "<tr>\n"
            + "<td style=\"width: 100%; text-align: center; padding: 20px;\">\n"
            + "<h3 style=\"color: #ffffff; font-family: Arial, sans-serif; font-weight: bold;\"> UNIVERSIDAD DE CUENCA</h3>\n"
            + "</td>\n"
            + "</tr>\n"
            + "</tbody>\n"
            + "</table>\n"
            + "<div style=\"padding: 20px; font-family: Arial, sans-serif; color: #333333;\">\n"
            + "<p>Estimado(a):</p>\n"
            + "<p><strong>{estimado_tag}</strong></p>\n"
            + "<p>{mensaje_principal}</p>\n"
            + "<p>A continuación, se encuentran los pagos actualizados:</p>\n"
            + "<table border=\"1\" style=\"width: 100%; border-collapse: collapse; text-align: left;\">\n"
            + "<thead>\n"
            + "<tr>\n"
            + "<th>ID de Pago</th>\n"
            + "<th>Identificación</th>\n"
            + "<th>Razón de Pago</th>\n"
            + "<th>Valor</th>\n"
            + "<th>Plataforma de Pago</th>\n"
            + "<th>Fecha de Pago</th>\n"
            + "<th>Estado</th>\n"
            + "</tr>\n"
            + "</thead>\n"
            + "<tbody>\n"
            + "{tabla_pagos}\n"
            + "</tbody>\n"
            + "</table>\n"
            + "<p><strong>{mensaje_adicional}</strong></p>\n"
            + "<p><em>Este es un correo generado y enviado automáticamente por el sistema pasarela de pagos. Por favor, no responda a este mensaje.</em></p>\n"
            + "<br>\n"
            + "<p>Atentamente,</p>\n"
            + "<p><strong>Universidad de Cuenca</strong></p>\n"
            + "</div>\n"
            + "<hr style=\"border: 0; border-top: 1px solid #cccccc; margin: 20px 0;\">\n";

    /*
     * Send an email to the user with the payment status
     */
    private String sendEmail(String issue, String name, List<String> email, PaymentStatus status, BigDecimal value,
            String plataforPayment, String courseName, String mainMessage, String additionalMessage, String idPayment,
            String identification, LocalDate date, String productCode) {
        EmailRequestDto emailRequestDto = new EmailRequestDto();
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
                colorStatus = "#A51008";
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

    /**
     * Envia un correo de notificación con un resumen de varios pagos cambiados de estado.
     */
    private String sendBulkEmail(String issue, String name, List<String> email, List<PaymentEntity> payments,
                                 String mainMessage, String additionalMessage) {
        EmailRequestDto emailRequestDto = new EmailRequestDto();
        String content = EMAIL_TEMPLATE_BULK;

        StringBuilder paymentsList = new StringBuilder();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        for (PaymentEntity payment : payments) {
            String statusColor = getStatusColor(payment.getPaymentStatus());
            String statusText = getStatusText(payment.getPaymentStatus());

            paymentsList.append("<tr>")
                    .append("<td>").append(payment.getPublicCode()).append("</td>")
                    .append("<td>").append(payment.getIdentification()).append("</td>")
                    .append("<td>").append(payment.getProductName()).append("</td>")
                    .append("<td>").append(payment.getTotalAmount()).append("</td>")
                    .append("<td>").append(payment.getPaymentOrder().getPlataformPay().getName()).append("</td>")
                    .append("<td>").append(payment.getPaymentDate() != null ? payment.getPaymentDate().format(formatter) : "N/A").append("</td>")
                    .append("<td style='color:").append(statusColor).append(";'>").append(statusText).append("</td>")
                    .append("</tr>");
        }

        // Reemplazar los tags en el contenido
        content = content.replace("{estimado_tag}", name.toUpperCase());
        content = content.replace("{mensaje_principal}", mainMessage);
        content = content.replace("{mensaje_adicional}", additionalMessage);
        content = content.replace("{tabla_pagos}", paymentsList.toString());

        // Configurar la solicitud del correo
        emailRequestDto.setAsunto(issue);
        emailRequestDto.setContenido(content);
        emailRequestDto.setDestinatarios(email);

        try {
            // Enviar el correo utilizando el cliente Feign
            emailCom.enviarCorreo(emailRequestDto);
            return "Correo enviado exitosamente";
        } catch (Exception e) {
            log.error("Error al enviar el correo: {}", e.getMessage(), e);
            return "Error al enviar el correo: " + e.getMessage();
        }
    }

    private String getStatusColor(PaymentStatus status) {
        return switch (status) {
            case COMPLETED -> "#00854d";
            case REVIEW -> "#0A56AE";
            case PENDING -> "#525c5a";
            case REJECTED, REVERSED -> "#A51008";
            default -> "#000000";
        };
    }

    private String getStatusText(PaymentStatus status) {
        return switch (status) {
            case COMPLETED -> "APROBADO";
            case REVIEW -> "REVISIÓN";
            case PENDING -> "PENDIENTE";
            case REJECTED -> "RECHAZADO";
            case REVERSED -> "REVERSADO";
            default -> "DESCONOCIDO";
        };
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

    /*
        Email the user when the payment order status is reversed
     */
    @Override
    public String sendEmailReversed(String name, List<String> email, PaymentStatus estado, BigDecimal valor,
                                    String plataforPayment, String observation, List<PaymentEntity> payments,
                                    String identification, LocalDate date) {
        String mainMessage = "Lamentamos informarle que los siguientes pagos han sido reversados.";
        String additionalMessage = "Observaciones de reverso: " + observation;
        return sendBulkEmail("Su orden de pago ha sido reversada", name, email,payments,
                mainMessage, additionalMessage);
    }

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
}
