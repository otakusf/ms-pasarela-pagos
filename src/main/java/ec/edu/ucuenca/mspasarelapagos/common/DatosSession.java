package ec.edu.ucuenca.mspasarelapagos.common;

import ec.edu.ucuenca.ms_app_ucuenca.dto.GasTokenUsuario;
import ec.edu.ucuenca.util.exception.UCuencaException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.Serializable;
import java.util.Optional;

public class DatosSession implements Serializable {

    private static final long serialVersionUID = 1L;
    private static Logger logger = LoggerFactory.getLogger(DatosSession.class);

    public static Optional<GasTokenUsuario> gasTokenUsuarioDeSesion(String user) {
        if (usuarioEstaAutenticadoEnSesion(user)) {
            try {
                GasTokenUsuario gasToken = new GasTokenUsuario();
                gasToken.idUsuario       = recuperarDatoSesionUnsafe("idUsuario");
                gasToken.identificacion  = recuperarDatoSesionUnsafe("identificacion");
                gasToken.nombre          = recuperarDatoSesionUnsafe("nombre");
                gasToken.usuario         = recuperarDatoSesionUnsafe("usuario");
                gasToken.correo          = recuperarDatoSesionUnsafe("correo");
                gasToken.token           = recuperarDatoSesionUnsafe("token");
                return Optional.of(gasToken);
            } catch (Exception e) {
                logger.error("[gasTokenUsuarioDeSesion] Imposible obtener sesion valida para usuario: "
                             + user
                             + ": "
                             + e.toString());
                return Optional.empty();
            }
        } else {
            return Optional.empty();
        }
    }

    private static Boolean usuarioEstaAutenticadoEnSesion(String user) {
        Optional<String> userOpt = recuperarDatoSesion("usuario");
        return userOpt.isPresent()
               && (userOpt.get().equals(user.trim().toLowerCase()));
    }

    private static Optional<String> recuperarDatoSesion(String key) {
        try {
            HttpServletRequest request = ((ServletRequestAttributes)
                                          RequestContextHolder.getRequestAttributes())
                                         .getRequest();
            String dato = request.getSession().getAttribute(key).toString();
            return Optional.of(dato);
        } catch (Exception e) {
            return Optional.empty();
        }
    }


    // [!]  Funciones inseguras
    //
    // Usar unicamente si `usuarioEstaAutenticadoEnSesion()`
    //
    private static String recuperarDatoSesionUnsafe(String key) {
        return recuperarDatoSesion(key).get();
    }

    /**
     * Retonra el usuario de session
     * @return
     * @throws UCuencaException
     */
    public String recuperaUsuario() throws UCuencaException  {

        try {
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            String usuario = request.getSession().getAttribute("usuario").toString();
            return usuario;

        } catch (Exception e) {
            return "usuarioSinAuditoria";
        }

    }

    /**
     * Retonra el token de session
     * @return
     * @throws UCuencaException
     */
    public String recuperaToken() throws UCuencaException  {

        try {
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            String token = request.getSession().getAttribute("token").toString();
            return token;
        } catch (Exception e) {
            return "";
        }

    }
}
