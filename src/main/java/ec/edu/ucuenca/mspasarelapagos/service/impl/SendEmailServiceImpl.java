package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ec.edu.ucuenca.mspasarelapagos.comunication.EmailCom;
import ec.edu.ucuenca.mspasarelapagos.model.dto.EmailRequestDto;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentStatus;
import ec.edu.ucuenca.mspasarelapagos.service.SendEmailService;

@Service
public class SendEmailServiceImpl implements SendEmailService {
   
    @Autowired
    private EmailCom emailCom;

    @Override
    public String sendEmail(String name, List<String> email, PaymentStatus estado, BigDecimal valor) {
        EmailRequestDto emailRequestDto = new EmailRequestDto();
        String contenido = "<table border=\"0\" style=\"border-collapse: collapse; width: 100%; background-color:#002856\">\n" +
        "                      \t<tbody>\n" +
        "                      \t<tr>\n" +
        "                          \t<td style=\"width: 100%; text-align: left;\"></td>\n" +
        "                      \t</tr>\n" +
        "                      \t</tbody>\n" +
        "                   \t</table>\n" +
        "                  \t \n" +
        "                   \t<hr/>\n" +
        "                   \t<br/>\n" +
        "                   \tEstimado(a):\n" +
        "                   \t<br/>\n" +
        "                   \t<br/>\n" +
        "                   \t{estimado_tag}\n" +
        "                   \t<br/>\n" +
        "                   \tEstado del pago:\n" +
        "                   \t{estado_tag}\n" +
        "                   \t<br/>\n" +
        "                   \tValor cancelado:\n" +
        "                   \t{valor_tag}\n" +
        "                   \t<br/>\n" +
        "                   \t<p>Nos complace informarle que su pago ha sido generado exitosamente.</p>\n" +
        "                   \t<br/>\n" +
        "                   \t<p>Por favor, no responda a este correo ya que ha sido generado automáticamente.</p>\n" +
        "                   \t<br>\n" +
        "\t\t\t\t\t<STRONG>Recuerde: La información adjunta es personal e intransferible, el uso de dicha información es de su responsabilidad</STRONG>\n" +
        "                   \n" +
        "                   \t<p><sup><em><strong>Este es un correo generado y enviado automáticamente desde el Sistema de Pagos. Por favor no responda.</strong></em></sup></p>\n" +
        "                   \t<br>\n" +
        "                   \t<hr/>";

        // Reemplazar los tags en el contenido
        contenido = contenido.replace("{estimado_tag}", name.toUpperCase());
        contenido = contenido.replace("{estado_tag}", estado.toString());
        contenido = contenido.replace("{valor_tag}", valor.toString());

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
}