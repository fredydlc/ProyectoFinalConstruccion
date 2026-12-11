package com.epiis.sportmanager.infrastructure.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Configuracion Spring Security + JWT + RBAC (Cap. III §3.4).
 *
 * <p>Define la cadena de filtros con politica stateless (sin sesion
 * HTTP), autorizacion por rol en cada endpoint y CORS para el portal
 * publico.</p>
 *
 * <p>Matriz RBAC (vinculada a los cuatro roles del caso):</p>
 * <ul>
 *   <li>POST /api/resultados/oficiales - ARBITRO (registro de marcador
 *       final validado).</li>
 *   <li>POST /api/partidos/{id}/marcador-vivo - ARBITRO.</li>
 *   <li>GET /api/categorias/{id}/tabla - PUBLICO, DELEGADO, ARBITRO,
 *       ORGANIZADOR (consulta publica).</li>
 *   <li>POST /api/disciplinas - ORGANIZADOR (incorporacion de deportes).</li>
 *   <li>POST /api/auth/login - permitAll.</li>
 * </ul>
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtTokenProvider tokenProvider;

    public SecurityConfig(JwtTokenProvider tokenProvider) {
        this.tokenProvider = tokenProvider;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(ex -> ex.authenticationEntryPoint(
                (request, response, authException) ->
                    response.sendError(401, "No autenticado")))
            .authorizeHttpRequests(auth -> auth
                // Consola web de demostracion (src/main/resources/static)
                .requestMatchers(HttpMethod.GET, "/", "/index.html", "/favicon.ico").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                .requestMatchers("/ws-marcador-vivo/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/resultados/oficiales").hasAnyRole(
                    Rol.ARBITRO.name(), Rol.ORGANIZADOR.name())
                .requestMatchers(HttpMethod.POST, "/api/partidos/*/marcador-vivo").hasAnyRole(
                    Rol.ARBITRO.name(), Rol.ORGANIZADOR.name())
                .requestMatchers(HttpMethod.GET, "/api/categorias", "/api/categorias/*/tabla",
                    "/api/categorias/*/equipos", "/api/categorias/*/partidos", "/api/disciplinas").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/categorias").hasRole(Rol.ORGANIZADOR.name())
                .requestMatchers(HttpMethod.POST, "/api/categorias/*/equipos").hasAnyRole(
                    Rol.ORGANIZADOR.name(), Rol.DELEGADO.name())
                .requestMatchers(HttpMethod.POST, "/api/partidos").hasRole(Rol.ORGANIZADOR.name())
                .requestMatchers(HttpMethod.POST, "/api/disciplinas").hasRole(Rol.ORGANIZADOR.name())
                .anyRequest().authenticated())
            .addFilterBefore(new JwtAuthFilter(tokenProvider),
                UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
        throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(false);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
