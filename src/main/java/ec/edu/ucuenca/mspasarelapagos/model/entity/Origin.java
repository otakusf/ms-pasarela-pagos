package ec.edu.ucuenca.mspasarelapagos.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "origin")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Origin {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_origin")
    private Integer idOrigin;

    @Column(name = "application_id", length = 50)
    private String applicationId;

    @Column(length = 50)
    private String name;
}