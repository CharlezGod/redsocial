package com.ejemplo.redsocial.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import jakarta.servlet.http.HttpServletResponse;

/**
 * Configuración de Spring Security: autenticación y autorización con JWT.
 *
 * - La API es "stateless": no se guarda sesión en el servidor; cada petición lleva su token.
 * - El login (/api/auth/login) entrega un JWT firmado con HS256.
 * - Las rutas /api/** exigen un token válido y, según el rol, permisos distintos.
 * - Las páginas (/, estáticos y la página de error) son públicas.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())   // no hay sesión ni cookies: la autenticación va en el encabezado Authorization
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Público: registro e inicio de sesión
                .requestMatchers("/api/auth/**").permitAll()
                // Cualquier usuario autenticado puede consultar y crear reportes
                .requestMatchers(HttpMethod.GET, "/api/misiones/**", "/api/reportes/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/reportes").authenticated()
                // Crear/editar/eliminar misiones y eliminar reportes: solo ADMIN o TRABAJADOR
                .requestMatchers("/api/misiones/**", "/api/reportes/**").hasAnyRole("ADMIN", "TRABAJADOR")
                .requestMatchers("/api/**").authenticated()
                // Páginas, archivos estáticos y /error: públicos (un 404 muestra la página de error)
                .anyRequest().permitAll())
            .oauth2ResourceServer(oauth -> oauth
                .jwt(jwt -> jwt.jwtAuthenticationConverter(convertidorJwt()))
                .authenticationEntryPoint((request, response, ex) ->
                    escribirJson(response, HttpServletResponse.SC_UNAUTHORIZED,
                        "Debes iniciar sesión para acceder a este recurso."))
                .accessDeniedHandler((request, response, ex) ->
                    escribirJson(response, HttpServletResponse.SC_FORBIDDEN,
                        "No tienes permisos para realizar esta acción.")));
        return http.build();
    }

    // El claim "rol" del token (ADMIN, TRABAJADOR, USUARIO) se convierte en la autoridad ROLE_<rol>
    private JwtAuthenticationConverter convertidorJwt() {
        JwtGrantedAuthoritiesConverter autoridades = new JwtGrantedAuthoritiesConverter();
        autoridades.setAuthoritiesClaimName("rol");
        autoridades.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter convertidor = new JwtAuthenticationConverter();
        convertidor.setJwtGrantedAuthoritiesConverter(autoridades);
        return convertidor;
    }

    private static void escribirJson(HttpServletResponse response, int estado, String mensaje) throws IOException {
        response.setStatus(estado);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"mensaje\":\"" + mensaje + "\"}");
    }

    // Cifrado de contraseñas con BCrypt
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Firma de tokens (HS256) con una clave secreta que viene de la configuración
    @Bean
    public JwtEncoder jwtEncoder(@Value("${app.jwt.secret}") String secreto) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(claveSecreta(secreto)));
    }

    // Verificación de los tokens que llegan en cada petición
    @Bean
    public JwtDecoder jwtDecoder(@Value("${app.jwt.secret}") String secreto) {
        return NimbusJwtDecoder.withSecretKey(claveSecreta(secreto)).macAlgorithm(MacAlgorithm.HS256).build();
    }

    private static SecretKey claveSecreta(String secreto) {
        return new SecretKeySpec(secreto.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }
}
