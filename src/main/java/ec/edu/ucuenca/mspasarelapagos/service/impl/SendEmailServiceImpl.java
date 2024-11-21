package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ec.edu.ucuenca.mspasarelapagos.comunication.EmailCom;
import ec.edu.ucuenca.mspasarelapagos.model.dto.EmailRequestDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.FileDto;
import ec.edu.ucuenca.mspasarelapagos.service.SendEmailService;

@Service
public class SendEmailServiceImpl implements SendEmailService {
   
    @Autowired
    private EmailCom emailCom;

    @Override
    public String sendEmail(String name, List<String> email){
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

        // Crear la lista de adjuntos
        List<FileDto> adjuntos = new ArrayList<>();
        for (FileDto file : emailRequestDto.getFiles()) {
            FileDto adjunto = new FileDto();
            adjunto.setFile(file.getFile());
            adjunto.setNameFile(file.getNameFile());
            adjuntos.add(adjunto);
        }

        // Crear la solicitud de correo
        EmailRequestDto correoRequest = new EmailRequestDto();
        correoRequest.setFiles(adjuntos);
        correoRequest.setIssue(emailRequestDto.getIssue());
        correoRequest.setContent(contenido);
        correoRequest.setAddressees(email);

        // Enviar el correo utilizando el cliente Feign
        emailCom.enviarCorreo(correoRequest);

        return "Correo enviado exitosamente";
    }
    
}
