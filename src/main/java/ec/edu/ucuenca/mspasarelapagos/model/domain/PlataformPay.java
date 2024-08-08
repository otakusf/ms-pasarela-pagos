package ec.edu.ucuenca.mspasarelapagos.model.domain;

import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
@Setter
@Getter
@AllArgsConstructor
public class PlataformPay extends Auditoria implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_plataform_pay")
    private Integer idPlatformPay;

    @Column(length = 50)
    private String name;

    @Column(length = 50)
    private String description;
}
