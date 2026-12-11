package com.epiis.sportmanager.infrastructure.web;

import com.epiis.sportmanager.infrastructure.persistence.entity.UsuarioEntity;
import com.epiis.sportmanager.infrastructure.persistence.repository.UsuarioJpaRepository;
import com.epiis.sportmanager.infrastructure.security.JwtTokenProvider;
import com.epiis.sportmanager.infrastructure.security.Rol;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Endpoints de autenticacion JWT (Cap. III §3.4 - seguridad).
 *
 * <p>{@code POST /api/auth/login} valida las credenciales contra la tabla
 * {@code usuarios} (hash BCrypt) y emite un token JWT con el claim
 * {@code rol}. {@code GET /api/auth/me} permite comprobar el token y el
 * rol actual del usuario autenticado.</p>
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UsuarioJpaRepository usuarios;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtTokenProvider tokenProvider,
                          UsuarioJpaRepository usuarios) {
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
        this.usuarios = usuarios;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
        @Valid @RequestBody LoginRequest request) {

        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.username(), request.password()));

        UsuarioEntity usuario = usuarios.findByUsername(authentication.getName())
            .orElseThrow(() -> new IllegalStateException(
                "Usuario autenticado no encontrado: " + authentication.getName()));
        Rol rol = Rol.valueOf(usuario.getRol());
        String token = tokenProvider.generarToken(usuario.getUsername(), rol);

        return ResponseEntity.ok(new LoginResponse(
            token,
            "Bearer",
            tokenProvider.getTtlMinutos() * 60,
            usuario.getUsername(),
            rol.name()));
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(Authentication authentication) {
        return ResponseEntity.ok(Map.of(
            "username", authentication.getName(),
            "authorities", List.copyOf(authentication.getAuthorities())));
    }

    /**
     * Cuerpo de la peticion de login.
     */
    public record LoginRequest(
        @NotBlank(message = "username es obligatorio") String username,
        @NotBlank(message = "password es obligatorio") String password
    ) {
    }

    /**
     * Respuesta con el token JWT emitido y sus metadatos.
     */
    public record LoginResponse(
        String token,
        String tipo,
        long expiraEnSegundos,
        String username,
        String rol
    ) {
    }
}
