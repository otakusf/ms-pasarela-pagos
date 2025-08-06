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
    private final String fullPathPrefix;

    public ApiKeyTimeFilter(String apiKeySecret, String horaInicioStr, String horaFinStr, String contextPath, String pathSuffix) {
        this.apiKeySecret = apiKeySecret;
        this.horaInicio = LocalTime.parse(horaInicioStr, DateTimeFormatter.ISO_LOCAL_TIME);
        this.horaFin = LocalTime.parse(horaFinStr, DateTimeFormatter.ISO_LOCAL_TIME);
        // Ensamblar la ruta completa: ej. "/api/pacificoBank/"
        if (!contextPath.endsWith("/")) contextPath += "/";
        if (pathSuffix.startsWith("/")) pathSuffix = pathSuffix.substring(1);
        this.fullPathPrefix = contextPath + pathSuffix;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return !path.startsWith(fullPathPrefix) || request.getMethod().equalsIgnoreCase("OPTIONS");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String apiKey = request.getHeader("X-API-KEY");
        if (apiKey == null || !apiKey.equals(this.apiKeySecret)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("API Key inválida o no proporcionada");
            return;
        }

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

