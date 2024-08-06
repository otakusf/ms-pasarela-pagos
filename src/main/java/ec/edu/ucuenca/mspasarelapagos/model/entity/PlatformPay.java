package ec.edu.ucuenca.mspasarelapagos.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "plataform_pay")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlatformPay {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_plataform_pay")
    private Integer idPlatformPay;

    @Column(length = 50)
    private String name;

    @Column(length = 50)
    private String description;
}
