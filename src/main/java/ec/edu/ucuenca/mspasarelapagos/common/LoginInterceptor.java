package ec.edu.ucuenca.mspasarelapagos.common;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;

import org.springframework.web.servlet.HandlerInterceptor;

public class LoginInterceptor implements HandlerInterceptor {

    public boolean preHandle(@NotNull HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        return true;
    }
}
