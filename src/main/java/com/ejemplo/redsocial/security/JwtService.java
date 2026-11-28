package com.ejemplo.redsocial.security;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.ejemplo.redsocial.model.Usuario;

/** Genera los tokens JWT que se entregan al iniciar sesión. */
@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final long minutosDeVida;

    public JwtService(JwtEncoder jwtEncoder,
                      @Value("${app.jwt.expiration-minutes:120}") long minutosDeVida) {
        this.jwtEncoder = jwtEncoder;
        this.minutosDeVida = minutosDeVida;
    }

    public String generarToken(Usuario usuario) {
        Instant ahora = Instant.now();
        String rol = usuario.getRol() == null ? "USUARIO" : usuario.getRol();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("ecoimpacto")
                .issuedAt(ahora)
                .expiresAt(ahora.plus(minutosDeVida, ChronoUnit.MINUTES))
                .subject(usuario.getUser())
                .claim("rol", rol)
                .claim("nombre", usuario.getNombre())
                .build();

        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(cabecera, claims)).getTokenValue();
    }

    public long getSegundosDeVida() {
        return minutosDeVida * 60;
    }
}
