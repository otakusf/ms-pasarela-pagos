package ec.edu.ucuenca.mspasarelapagos.model.entity;

import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

import java.io.Serializable;

@Audited

@Setter
@Getter
@Entity
@Table(name = "plataform_pay")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlataformPayEntity extends Auditoria implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_plataform_pay")
    private Integer idPlataformPay;

    @Column(length = 50)
    private String name;

    @Column(length = 50)
    private String description;
}
