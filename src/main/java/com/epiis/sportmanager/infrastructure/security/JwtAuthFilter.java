package com.epiis.sportmanager.infrastructure.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Filtro JWT para autenticacion stateless (Cap. III §3.4 - seguridad).
 *
 * <p>Intercepta cada peticion REST, extrae el token JWT del header
 * {@code Authorization: Bearer <token>}, lo valida via
 * {@link JwtTokenProvider}, y popula el
 * {@code SecurityContext} con la autenticacion del usuario y su rol.</p>
 *
 * <p>Si el token es invalido o expiro, el filtro no lanza excepcion:
 * simplemente no popula el contexto, y Spring Security devolvera 401.
 * El {@code GlobalExceptionHandler} traduce esto a una respuesta JSON
 * consistente con el resto del API.</p>
 */
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthFilter.class);
    private static final String HEADER = "Authorization";
    private static final String PREFIJO = "Bearer ";

    private final JwtTokenProvider tokenProvider;

    public JwtAuthFilter(JwtTokenProvider tokenProvider) {
        this.tokenProvider = tokenProvider;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                      HttpServletResponse response,
                                      FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader(HEADER);
        if (header != null && header.startsWith(PREFIJO)) {
            String token = header.substring(PREFIJO.length());
            try {
                Claims claims = tokenProvider.validarToken(token);
                String username = claims.getSubject();
                Rol rol = tokenProvider.extraerRol(claims);
                var auth = new UsernamePasswordAuthenticationToken(
                    username, null, List.of(new SimpleGrantedAuthority(rol.autoridad())));
                SecurityContextHolder.getContext().setAuthentication(auth);
                // Propagar correlationId al MDC para logs estructurados
                org.slf4j.MDC.put("correlationId", tokenProvider.extraerCorrelationId(claims).toString());
            } catch (Exception ex) {
                log.debug("Token JWT invalido: {}", ex.getMessage());
                SecurityContextHolder.clearContext();
            }
        }
        try {
            filterChain.doFilter(request, response);
        } finally {
            org.slf4j.MDC.remove("correlationId");
        }
    }
}
