package ec.edu.ucuenca.mspasarelapagos.config.auditoria;



import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.util.enumeration.EstadoErrorEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.AuditorAware;

import java.util.Optional;

public class AuditorAwareImpl implements AuditorAware<String> {

    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public Optional<String> getCurrentAuditor() {
        try {
            String usuario = new DatosSession().recuperaUsuario();
            return Optional.of(usuario);
        } catch (Exception e) {
            String error = "Error: " + this.getClass().getSimpleName() + "." + new Object() {
            }.getClass().getEnclosingMethod().getName() + ":" + EstadoErrorEnum.EJECUCION.getCode() + " "
                    + e.toString();
            if (!error.contains(EstadoErrorEnum.VALIDACION.getCode()))
                logger.error(error);
            return Optional.of("usuarioSinAuditoria");
        }
    }

}

