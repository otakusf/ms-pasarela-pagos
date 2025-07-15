package ec.edu.ucuenca.mspasarelapagos.security;

import ec.edu.ucuenca.mspasarelapagos.common.util.faker.BannerFinancialTransactionFaker;
import ec.edu.ucuenca.mspasarelapagos.repository.BannerFinancialTransactionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Inyectamos los valores desde application.properties usando @Value
    @Value("${api.security.key}")
    private String apiKey;

    @Value("${api.security.allowed-start-time}")
    private String startTime;

    @Value("${api.security.allowed-end-time}")
    private String endTime;

    // @Autowired
    // private JwtTokenFilter jwtTokenFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // Creamos una instancia de nuestro filtro pasándole los valores inyectados
        ApiKeyTimeFilter apiKeyTimeFilter = new ApiKeyTimeFilter(apiKey, startTime, endTime);

        http.csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults()) // <--- This line is missing
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Usamos la instancia del filtro que acabamos de crear
                .addFilterBefore(apiKeyTimeFilter, UsernamePasswordAuthenticationFilter.class)
                .authorizeHttpRequests(authz -> authz
                        .requestMatchers("/api/pacificoBank/**").authenticated()
                        .anyRequest().permitAll());

        return http.build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("*"));
        configuration.setAllowedMethods(Arrays.asList("*"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
