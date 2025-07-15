package ec.edu.ucuenca.mspasarelapagos.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ApiKeyTimeFilter extends OncePerRequestFilter {
    private final String apiKeySecret;
    private final LocalTime horaInicio;
    private final LocalTime horaFin;

    /**
     * Constructor que recibe los valores de configuración.
     * 
     * @param apiKeySecret  La API Key secreta leída desde las propiedades.
     * @param horaInicioStr La hora de inicio permitida como un String (ej.
     *                      "08:00").
     * @param horaFinStr    La hora de fin permitida como un String (ej. "17:00").
     */
    public ApiKeyTimeFilter(String apiKeySecret, String horaInicioStr, String horaFinStr) {
        this.apiKeySecret = apiKeySecret;
        // Parseamos los strings de tiempo a objetos LocalTime
        this.horaInicio = LocalTime.parse(horaInicioStr, DateTimeFormatter.ISO_LOCAL_TIME);
        this.horaFin = LocalTime.parse(horaFinStr, DateTimeFormatter.ISO_LOCAL_TIME);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();
        return !path.startsWith("/api/pacificoBank/") || request.getMethod().equals("OPTIONS");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        // 1. Extraer la API Key de la cabecera
        String apiKey = request.getHeader("X-API-KEY");
        // 2. Validar la API Key usando el valor de las propiedades
        if (apiKey == null || !apiKey.equals(this.apiKeySecret)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("API Key invalida o no proporcionada");
            return;
        }
        // 3. Validar el Horario usando los valores de las propiedades
        LocalTime horaActual = LocalTime.now();
        if (horaActual.isBefore(this.horaInicio) || horaActual.isAfter(this.horaFin)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write(String.format("Acceso fuera del horario permitido (%s - %s)",
                    this.horaInicio.format(DateTimeFormatter.ISO_LOCAL_TIME),
                    this.horaFin.format(DateTimeFormatter.ISO_LOCAL_TIME)));
            return;
        }

        Authentication authentication = new ApiKeyAuthentication(apiKey, AuthorityUtils.NO_AUTHORITIES);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        filterChain.doFilter(request, response);
    }
}
