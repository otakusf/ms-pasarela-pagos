package ec.edu.ucuenca.mspasarelapagos.model.entity;

import ec.edu.ucuenca.ucuenca.generico.auditoria.modelado.Auditoria;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Comment;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.io.Serializable;
import java.util.Map;

/**
 * Class model object payment entity
 * 
 * @author david.penafiel
 * @version 1.0
 */

@Setter
@Getter
@Entity
@Table(name = "product_key")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductKeyEntity extends Auditoria implements Serializable {

    // For future maintainers:
    // I just want to say that, in my humble opinion, this is the stupidest and most
    // brilliant idea I've come up with so far during the development of this
    // project. This will either solve a lot of problems or blow up so hard that
    // I'll feel it in my next life. Good luck—let's be careful out there.

    /**
     * id payment
     */
    @Comment("Id used to relate other tables with a composite, variable product key from external services")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_product_key")
    private Long idProductKey;

    @Column(name = "key_type", nullable = false)
    private String keyType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "product_key", nullable = false)
    private Map<String, Object> productKey;

}
