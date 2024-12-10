package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.comunication.EmailCom;
import ec.edu.ucuenca.mspasarelapagos.comunication.PersonCom;
import ec.edu.ucuenca.mspasarelapagos.model.dto.EmailRequestDto;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentStatus;
import ec.edu.ucuenca.mspasarelapagos.service.SendEmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class SendEmailServiceImpl implements SendEmailService {

    @Autowired
    private EmailCom emailCom;

    @Value("${linkAdministrator}")
    private String linkAdministrator;

    @Override
    public String sendEmail(String name, List<String> email, PaymentStatus estado, BigDecimal valor,
            String plataforPayment) {
        EmailRequestDto emailRequestDto = new EmailRequestDto();
        String contenido = "<table border=\"0\" style=\"border-collapse: collapse; width: 100%; background-color:#002856; color: #ffffff; font-family: Arial, sans-serif;\">\n"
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
                "\t<p>Le damos una cordial bienvenida a la comunidad UCUENCA. Nos complace informarle que su pago ha sido registrado exitosamente.</p>\n"
                +
                "\t<p>A continuación, se encuentra la información correspondiente:</p>\n" +
                "\t<p><strong>Forma de pago: </strong>{plataformPayment_tag} </p>\n" +
                "\t<p><strong>Estado del pago: </strong>{estado_tag}</p>\n" +
                "\t<p><strong>Valor establecido: ${valor_tag}</strong> </p>\n" +
                "\t<p><strong>Recuerde: La información adjunta es personal e intransferible. Por favor, no la comparta con terceros.</strong></p>\n"
                +
                "\t<p><em>Este es un correo generado y enviado automáticamente por el sistema pasarela de pagos. Por favor, no responda a este mensaje.</em></p>\n"
                +
                "\t<br>\n" +
                "\t<p>Atentamente,</p>\n" +
                "\t<p><strong>Universidad de Cuenca</strong></p>\n" +
                "</div>\n" +
                "<hr style=\"border: 0; border-top: 1px solid #cccccc; margin: 20px 0;\">\n";

        String estadoTag;
        String colorEstado;
        switch (estado) {
            case COMPLETED:
                estadoTag = "APROBADO";
                colorEstado = "#00854d";
                break;
            case REVIEW:
                estadoTag = "REVISIÓN";
                colorEstado = "#0A56AE";
                break;
            case PENDING:
                estadoTag = "PENDIENTE";
                colorEstado = "#525c5a";
                break;
            case REJECTED:
                estadoTag = "RECHAZADO";
                colorEstado = "#A51008";
                break;
            default:
                return "Error al enviar el correo: Estado de pago no válido";
        }
        // Reemplazar los tags en el contenido
        contenido = contenido.replace("{estimado_tag}", name.toUpperCase());
        contenido = contenido.replace("{estado_tag}",
                "<span style=\"color:" + colorEstado + ";\">" + estadoTag + "</span>");
        contenido = contenido.replace("{valor_tag}", valor.toString());
        contenido = contenido.replace("{plataformPayment_tag}", plataforPayment.toUpperCase());

        // Crear la solicitud de correo
        emailRequestDto.setAsunto("Pago generado exitosamente");
        emailRequestDto.setContenido(contenido);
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

    @Override
    public String sendEmailReject(String name, List<String> email, PaymentStatus estado, BigDecimal valor,
            String plataforPayment, String observation) {
        EmailRequestDto emailRequestDto = new EmailRequestDto();
        String contenido = "<table border=\"0\" style=\"border-collapse: collapse; width: 100%; background-color:#002856; color: #ffffff; font-family: Arial, sans-serif;\">\n"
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
                "\t<p>Le damos un cordial saludo desde UCUENCA. Le informamos que su pago ha sido rechazado.</p>\n"
                +
                "\t<p>A continuación, se encuentra el detalle del mismo:</p>\n" +
                "\t<p><strong>Forma de pago: </strong>{plataformPayment_tag} </p>\n" +
                "\t<p><strong>Estado del pago: </strong>{estado_tag}</p>\n" +
                "\t<p><strong>Valor establecido: ${valor_tag}</strong> </p>\n" +
                "\t<p><strong>Observaciones de rechazo:</strong> {observation_tag} </p>\n" +
                "\t<p>Para poder adquirir su producto/servicio debe realizar el proceso nuevamente.</p>\n"
                +
                "\t<p><strong>Recuerde: La información adjunta es personal e intransferible. Por favor, no la comparta con terceros.</strong></p>\n"
                +
                "\t<p><em>Este es un correo generado y enviado automáticamente por el sistema pasarela de pagos. Por favor, no responda a este mensaje.</em></p>\n"
                +
                "\t<br>\n" +
                "\t<p>Atentamente,</p>\n" +
                "\t<p><strong>Universidad de Cuenca</strong></p>\n" +
                "</div>\n" +
                "<hr style=\"border: 0; border-top: 1px solid #cccccc; margin: 20px 0;\">\n";

        String estadoTag;
        String colorEstado;
        switch (estado) {
            case REJECTED:
                estadoTag = "RECHAZADO";
                colorEstado = "#A51008";
                break;
            default:
                return "Error al enviar el correo: Estado de pago no válido";
        }
        // Reemplazar los tags en el contenido
        contenido = contenido.replace("{estimado_tag}", name.toUpperCase());
        contenido = contenido.replace("{estado_tag}",
                "<span style=\"color:" + colorEstado + ";\">" + estadoTag + "</span>");
        contenido = contenido.replace("{valor_tag}", valor.toString());
        contenido = contenido.replace("{plataformPayment_tag}", plataforPayment.toUpperCase());
        contenido = contenido.replace("{observation_tag}", observation);

        // Crear la solicitud de correo
        emailRequestDto.setAsunto("Su pago ha sido rechazado");
        emailRequestDto.setContenido(contenido);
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
     * Method to send an email to the administrators when tha status payment is
     * REVIEW
     * 
     * @param email
     * @param estado
     * @param valor
     * @param nameClient
     * @return
     */
    @Override
    public String sendEmailAdministrator(List<String> email, PaymentStatus estado, BigDecimal valor, String nameClient,
            String plataforPayment) {
        EmailRequestDto emailRequestDto = new EmailRequestDto();
        String contenido = "<table border=\"0\" style=\"border-collapse: collapse; width: 100%; background-color:#002856; color: #ffffff; font-family: Arial, sans-serif;\">\n"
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
                "\t<p>Tiene una revisión pendiente por comprobar, por favor, validar la misma.</p>\n" +
                "\t<p>A continuación, se encuentra la información correspondiente:</p>\n" +
                "\t<p><strong>Cliente: {name_client_tag}</strong> </p>\n" +
                "\t<p><strong>Forma de pago: </strong>{plataformPayment_tag} </p>\n" +
                "\t<p><strong>Estado del pago: </strong>{estado_tag}</p>\n" +
                "\t<p><strong>Valor establecido: ${valor_tag}</strong> </p>\n" +
                "\t<p>Para revisar las evidencias presentadas, puede dirigirse <a href=\"{link_administrator_tag}\">aquí</a> .</p>\n"
                +
                "\t<p><strong>Recuerde: La información adjunta es personal e intransferible. Por favor, no la comparta con terceros.</strong></p>\n"
                +
                "\t<p><em>Este es un correo generado y enviado automáticamente por el sistema pasarela de pagos. Por favor, no responda a este mensaje.</em></p>\n"
                +
                "\t<br>\n" +
                "\t<p>Atentamente,</p>\n" +
                "\t<p><strong>Universidad de Cuenca</strong></p>\n" +
                "</div>\n" +
                "<hr style=\"border: 0; border-top: 1px solid #cccccc; margin: 20px 0;\">\n";

        String estadoTag;
        String colorEstado;
        switch (estado) {
            case REVIEW:
                estadoTag = "REVISIÓN";
                colorEstado = "#0A56AE";
                break;
            default:
                return "Error al enviar el correo: Estado de pago no válido";
        }
        // Reemplazar los tags en el contenido
        contenido = contenido.replace("{name_client_tag}", nameClient.toUpperCase());
        contenido = contenido.replace("{estado_tag}",
                "<span style=\"color:" + colorEstado + ";\">" + estadoTag + "</span>");
        contenido = contenido.replace("{valor_tag}", valor.toString());
        contenido = contenido.replace("{link_administrator_tag}", linkAdministrator);
        contenido = contenido.replace("{plataformPayment_tag}", plataforPayment.toUpperCase());

        // Crear la solicitud de correo
        emailRequestDto.setAsunto("Pago en estado Revisión");
        emailRequestDto.setContenido(contenido);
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
}
