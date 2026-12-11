package com.epiis.sportmanager.infrastructure.security;

import com.epiis.sportmanager.infrastructure.persistence.entity.UsuarioEntity;
import com.epiis.sportmanager.infrastructure.persistence.repository.UsuarioJpaRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Carga de usuarios para autenticacion con Spring Security.
 *
 * <p>Lee la tabla {@code usuarios}, valida el hash BCrypt mediante el
 * {@code PasswordEncoder} configurado y expone el rol como autoridad
 * {@code ROLE_<ROL>}, que es la misma convencion usada por
 * {@link JwtAuthFilter} al procesar el token JWT.</p>
 */
@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioJpaRepository usuarios;

    public UsuarioDetailsService(UsuarioJpaRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UsuarioEntity usuario = usuarios.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException(
                "Usuario no encontrado: " + username));

        Rol rol = Rol.valueOf(usuario.getRol());

        return User.withUsername(usuario.getUsername())
            .password(usuario.getPasswordHash())
            .authorities(List.of(new SimpleGrantedAuthority(rol.autoridad())))
            .disabled(!Boolean.TRUE.equals(usuario.getActivo()))
            .build();
    }
}
