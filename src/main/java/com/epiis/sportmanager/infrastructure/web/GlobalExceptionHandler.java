package com.epiis.sportmanager.infrastructure.web;

import com.epiis.sportmanager.domain.exceptions.DeporteNoSoportadoException;
import com.epiis.sportmanager.domain.exceptions.MarcadorInvalidoException;
import com.epiis.sportmanager.domain.exceptions.ReglaPuntuacionVioladaException;
import com.epiis.sportmanager.domain.exceptions.ResultadoNoEncontradoException;
import com.epiis.sportmanager.domain.exceptions.ResultadoOficialInmutableException;
import com.epiis.sportmanager.domain.exceptions.ResultadoYaPublicadoException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Manejador global de errores REST (Cap. III §3.4 - REST API).
 *
 * <p>Traduce las excepciones de dominio a respuestas HTTP con un cuerpo
 * JSON consistente. Cada respuesta incluye:</p>
 * <ul>
 *   <li>{@code timestamp}: instante del error.</li>
 *   <li>{@code status}: codigo HTTP.</li>
 *   <li>{@code error}: mensaje breve.</li>
 *   <li>{@code detail}: mensaje detallado de la excepcion.</li>
 *   <li>{@code path}: path solicitado (opcional).</li>
 * </ul>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResultadoYaPublicadoException.class)
    public ResponseEntity<Map<String, Object>> yaPublicado(ResultadoYaPublicadoException ex) {
        return responder(HttpStatus.CONFLICT, "Resultado ya publicado", ex.getMessage());
    }

    @ExceptionHandler(ResultadoOficialInmutableException.class)
    public ResponseEntity<Map<String, Object>> inmutable(ResultadoOficialInmutableException ex) {
        return responder(HttpStatus.CONFLICT, "Resultado oficial inmutable", ex.getMessage());
    }

    @ExceptionHandler(ResultadoNoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> noEncontrado(ResultadoNoEncontradoException ex) {
        return responder(HttpStatus.NOT_FOUND, "Resultado no encontrado", ex.getMessage());
    }

    @ExceptionHandler(DeporteNoSoportadoException.class)
    public ResponseEntity<Map<String, Object>> deporteNoSoportado(DeporteNoSoportadoException ex) {
        return responder(HttpStatus.BAD_REQUEST, "Deporte no soportado", ex.getMessage());
    }

    @ExceptionHandler(MarcadorInvalidoException.class)
    public ResponseEntity<Map<String, Object>> marcadorInvalido(MarcadorInvalidoException ex) {
        return responder(HttpStatus.BAD_REQUEST, "Marcador invalido", ex.getMessage());
    }

    @ExceptionHandler(ReglaPuntuacionVioladaException.class)
    public ResponseEntity<Map<String, Object>> reglaViolada(ReglaPuntuacionVioladaException ex) {
        return responder(HttpStatus.UNPROCESSABLE_ENTITY, "Regla de puntuacion violada", ex.getMessage());
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<Map<String, Object>> concurrencia(OptimisticLockingFailureException ex) {
        return responder(HttpStatus.CONFLICT,
            "Conflicto de concurrencia",
            "La version del agregado fue modificada por otra transaccion. Reintente la operacion.");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> argumentoIlegal(IllegalArgumentException ex) {
        return responder(HttpStatus.BAD_REQUEST, "Argumento invalido", ex.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> estadoIlegal(IllegalStateException ex) {
        return responder(HttpStatus.CONFLICT, "Estado ilegal", ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validacion(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new HashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            errores.put(fe.getField(), fe.getDefaultMessage());
        }
        Map<String, Object> body = cuerpoBase(HttpStatus.BAD_REQUEST, "Validacion fallida", "Errores de validacion en el cuerpo de la peticion");
        body.put("errores", errores);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, Object>> credencialesInvalidas(BadCredentialsException ex) {
        return responder(HttpStatus.UNAUTHORIZED, "Credenciales invalidas",
            "Usuario o contrasena incorrectos");
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, Object>> noAutenticado(AuthenticationException ex) {
        return responder(HttpStatus.UNAUTHORIZED, "No autenticado", ex.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> accesoDenegado(AccessDeniedException ex) {
        return responder(HttpStatus.FORBIDDEN, "Acceso denegado", "No tiene el rol requerido para esta operacion");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> generico(Exception ex) {
        log.error("Error no controlado", ex);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno", ex.getMessage());
    }

    private ResponseEntity<Map<String, Object>> responder(HttpStatus status, String error, String detail) {
        return ResponseEntity.status(status).body(cuerpoBase(status, error, detail));
    }

    private Map<String, Object> cuerpoBase(HttpStatus status, String error, String detail) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", status.value());
        body.put("error", error);
        body.put("detail", detail);
        return body;
    }
}
