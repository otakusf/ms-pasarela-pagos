package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Class model object origin entity
 *
 * @author jonnathan.valdez, mayra.llanos
 * @version 1.0
 */

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SubOriginDTO {
    /**
     * id origin
     */
    private Long idSubOrigin;

    private String name;

    private Long originId;

    private List<SubOriginEmailDTO> emails;

    // @OneToMany(mappedBy = "subOrigin")
    // List<SubOriginEmailConfigEntity> subOriginConfigs;

}
