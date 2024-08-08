package ec.edu.ucuenca.mspasarelapagos.model.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Origin {

    private Integer idOrigin;
    private String applicationId;
    private String name;

}