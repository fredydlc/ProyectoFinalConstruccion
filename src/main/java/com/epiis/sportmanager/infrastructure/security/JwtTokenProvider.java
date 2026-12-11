package com.epiis.sportmanager.infrastructure.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

/**
 * Generador y validador de tokens JWT (Cap. III §3.4 - seguridad).
 *
 * <p>Emite tokens con TTL corto (15 min por defecto) y refresh token
 * rotativo. El claim {@code rol} autoriza la invocacion a cada caso de
 * uso en el REST Controller.</p>
 *
 * <p>Usa HMAC-SHA256 con la clave configurada en
 * {@code sportmanager.security.jwt.secret}; la clave debe tener al
 * menos 256 bits (32 bytes) para satisfacer JJJWT.</p>
 */
@Component
public class JwtTokenProvider {

    private static final Logger log = LoggerFactory.getLogger(JwtTokenProvider.class);

    private final SecretKey clave;
    private final long ttlMinutos;
    private final String emisor;

    public JwtTokenProvider(
        @Value("${sportmanager.security.jwt.secret}") String secreto,
        @Value("${sportmanager.security.jwt.ttl-minutes:15}") long ttlMinutos,
        @Value("${sportmanager.security.jwt.issuer:sportmanager.epiis}") String emisor) {
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.ttlMinutos = ttlMinutos;
        this.emisor = emisor;
    }

    /**
     * Genera un token JWT para un usuario con rol.
     *
     * @param username nombre de usuario (claim {@code sub}).
     * @param rol rol del usuario (claim {@code rol}).
     * @return token JWT compacto.
     */
    public String generarToken(String username, Rol rol) {
        Instant ahora = Instant.now();
        Instant expira = ahora.plus(Duration.ofMinutes(ttlMinutos));
        return Jwts.builder()
            .issuer(emisor)
            .subject(username)
            .claim("rol", rol.name())
            .claim("jti", UUID.randomUUID().toString())
            .issuedAt(Date.from(ahora))
            .expiration(Date.from(expira))
            .signWith(clave)
            .compact();
    }

    /**
     * Valida un token JWT y extrae sus claims.
     *
     * @param token token JWT compacto.
     * @return claims extraidos si el token es valido.
     * @throws io.jsonwebtoken.JwtException si el token es invalido, expiro
     *         o la firma no coincide.
     */
    public Claims validarToken(String token) {
        return Jwts.parser()
            .verifyWith(clave)
            .requireIssuer(emisor)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    /**
     * Extrae el rol del token validado.
     */
    public Rol extraerRol(Claims claims) {
        String rolName = claims.get("rol", String.class);
        if (rolName == null) {
            throw new IllegalArgumentException("Token sin claim rol");
        }
        return Rol.valueOf(rolName);
    }

    /**
     * Extrae el correlation ID del token (claim {@code jti}).
     */
    public UUID extraerCorrelationId(Claims claims) {
        String jti = claims.getId();
        return jti != null ? UUID.fromString(jti) : UUID.randomUUID();
    }

    public long getTtlMinutos() {
        return ttlMinutos;
    }
}
