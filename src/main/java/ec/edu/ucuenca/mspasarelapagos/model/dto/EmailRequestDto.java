package ec.edu.ucuenca.mspasarelapagos.model.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EmailRequestDto {

    private String asunto;
    private String contenido;
    private List<String> destinatarios;

}
