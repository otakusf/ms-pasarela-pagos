package ec.edu.ucuenca.mspasarelapagos.model.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
public class PersonBasic {
    private Long idPersona;
    private String tipoIdentificacion;
    private Integer idTipoIdentificacion;
    private String identificacion;
    private String clasePersona;
    private String nombrePrimero;
    private String nombreSegundo;
    private String apellidoPrimero;
    private String apellidoSegundo;
    private String correo;
    private String correoInstitucional;
    private String nombreCompletoPorApellidos;
    private String nombreCompleto;
    @JsonFormat(
            pattern = "yyyy-MM-dd'T'HH:mm:ss"
    )
    private Date fechaNacimiento;
    private String tipoSangre;
    private String telefono1;
    private String celular1;
    private String idFoto;
}
