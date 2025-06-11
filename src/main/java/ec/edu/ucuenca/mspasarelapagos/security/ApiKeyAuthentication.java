package ec.edu.ucuenca.mspasarelapagos.security;

import org.springframework.security.core.Authentication;

import java.util.Collections;

public class ApiKeyAuthentication implements Authentication {
    private final String apiKey;

    public ApiKeyAuthentication(String apiKey, java.util.Collection<? extends org.springframework.security.core.GrantedAuthority> authorities) {
        this.apiKey = apiKey;
    }

    @Override
    public java.util.Collection<? extends org.springframework.security.core.GrantedAuthority> getAuthorities() { return Collections.emptyList(); }
    @Override
    public Object getCredentials() { return null; }
    @Override
    public Object getDetails() { return null; }
    @Override
    public Object getPrincipal() { return apiKey; }
    @Override
    public boolean isAuthenticated() { return true; }
    @Override
    public void setAuthenticated(boolean isAuthenticated) throws IllegalArgumentException {}
    @Override
    public String getName() { return null; }
}
