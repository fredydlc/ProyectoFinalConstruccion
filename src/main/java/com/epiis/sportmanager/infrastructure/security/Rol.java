package com.epiis.sportmanager.infrastructure.security;

/**
 * Roles de usuario del sistema SportManager (Cap. III §3.4 - JWT + RBAC).
 *
 * <p>Los cuatro roles declarados en el caso (Cap. I §1.1):</p>
 * <ul>
 *   <li>{@link #ORGANIZADOR}: administra campeonatos, categorias y calendario.</li>
 *   <li>{@link #ARBITRO}: registra incidencias y marcadores durante el partido.</li>
 *   <li>{@link #DELEGADO}: valida y reclama sobre resultados de sus equipos.</li>
 *   <li>{@link #PUBLICO}: consulta posiciones, fixture y resultados en vivo.</li>
 * </ul>
 *
 * <p>El claim {@code rol} del JWT autoriza la invocacion a cada caso de
 * uso en el REST Controller (Cap. III §3.4 - JWT con claims de rol).</p>
 */
public enum Rol {
    ORGANIZADOR,
    ARBITRO,
    DELEGADO,
    PUBLICO;

    /**
     * Autoridad Spring Security con prefijo {@code ROLE_}.
     */
    public String autoridad() {
        return "ROLE_" + name();
    }
}
