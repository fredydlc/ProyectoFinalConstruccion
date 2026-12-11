package com.epiis.sportmanager.application.usecase;

import com.epiis.sportmanager.application.dto.DisciplinaDTO;
import com.epiis.sportmanager.application.dto.IncorporarDisciplinaCommand;
import com.epiis.sportmanager.application.ports.in.IncorporarDisciplinaUseCase;
import com.epiis.sportmanager.domain.exceptions.DeporteNoSoportadoException;
import com.epiis.sportmanager.domain.exceptions.ReglaPuntuacionVioladaException;
import com.epiis.sportmanager.domain.model.aggregates.ResultadoEnVivo;
import com.epiis.sportmanager.domain.model.reglas.ReglaPuntuacion;
import com.epiis.sportmanager.domain.model.reglas.ReglaPuntuacionFactory;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import com.epiis.sportmanager.domain.model.valueobjects.Marcador;
import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;

import java.util.Objects;

/**
 * Implementacion del caso de uso {@code IncorporarDisciplina}.
 *
 * <p>Aplicacion concreta del principio OCP (Cap. II §2.1): registra una
 * nueva implementacion de {@link ReglaPuntuacion} en la fabrica sin
 * modificar el codigo de los consumidores. Permite incorporar
 * disciplinas nuevas (p.ej. TENIS, NATACION) en runtime.</p>
 *
 * <p>Flujo:</p>
 * <ol>
 *   <li>Carga la clase implementacion por reflexion desde el classpath.</li>
 *   <li>Instancia la implementacion (debe tener constructor sin args).</li>
 *   <li>Verifica el cumplimiento de LSP: invoca {@code calcular(...)} con
 *       un resultado de prueba y comprueba que devuelve {@code Puntos}
 *       no negativo y no nulo.</li>
 *   <li>Registra la implementacion en {@link ReglaPuntuacionFactory}.</li>
 *   <li>Devuelve DTO confirmando el registro.</li>
 * </ol>
 *
 * <p>Vinculado al caso de prueba TC-02 del Cap. III: incorporacion de
 * TENIS respetando LSP.</p>
 */
public final class IncorporarDisciplinaUseCaseImpl
    implements IncorporarDisciplinaUseCase {

    private final ReglaPuntuacionFactory factoryReglas;

    public IncorporarDisciplinaUseCaseImpl(ReglaPuntuacionFactory factoryReglas) {
        this.factoryReglas = Objects.requireNonNull(factoryReglas);
    }

    @Override
    public DisciplinaDTO ejecutar(IncorporarDisciplinaCommand command) {
        Objects.requireNonNull(command, "command");

        ReglaPuntuacion implementacion = cargarImplementacion(
            command.claseImplementacion());

        verificarContratoLSP(implementacion, command.deporte());

        factoryReglas.registrar(implementacion);

        return new DisciplinaDTO(
            command.deporte(),
            command.claseImplementacion(),
            factoryReglas.totalReglasRegistradas());
    }

    /**
     * Carga la clase implementacion por reflexion y la instancia.
     *
     * <p>La clase debe:</p>
     * <ul>
     *   <li>Estar en el classpath.</li>
     *   <li>Implementar {@link ReglaPuntuacion}.</li>
     *   <li>Tener un constructor publico sin argumentos.</li>
     * </ul>
     */
    @SuppressWarnings("unchecked")
    private ReglaPuntuacion cargarImplementacion(String claseImplementacion) {
        try {
            Class<?> clazz = Class.forName(claseImplementacion);
            if (!ReglaPuntuacion.class.isAssignableFrom(clazz)) {
                throw new IllegalArgumentException(
                    "La clase " + claseImplementacion
                    + " no implementa ReglaPuntuacion");
            }
            Class<? extends ReglaPuntuacion> reglaClass =
                (Class<? extends ReglaPuntuacion>) clazz;
            return reglaClass.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException ex) {
            throw new IllegalArgumentException(
                "No se pudo instanciar la implementacion " + claseImplementacion
                + ": " + ex.getMessage(), ex);
        }
    }

    /**
     * Verifica el cumplimiento de LSP antes de registrar la implementacion.
     *
     * <p>Construye un resultado de prueba con marcador 1-0 y llama a
     * {@code calcular(...)} y {@code validar(...)}. Comprueba que:</p>
     * <ul>
     *   <li>El deporte declarado por la implementacion coincide con el
     *       deporte del comando.</li>
     *   <li>{@code calcular(...)} devuelve un {@code Puntos} no nulo y
     *       no negativo.</li>
     *   <li>{@code validar(...)} no lanza excepcion inesperada.</li>
     * </ul>
     */
    private void verificarContratoLSP(ReglaPuntuacion implementacion, Deporte deporte) {
        if (implementacion.deporte() != deporte) {
            throw new IllegalArgumentException(
                "La implementacion declara deporte " + implementacion.deporte()
                + " pero el comando indica " + deporte);
        }
        ResultadoEnVivo resultadoPrueba = ResultadoEnVivo.crear(
            PartidoId.generar(), deporte, Marcador.de(3, 0));
        if (!implementacion.validar(resultadoPrueba)) {
            throw new ReglaPuntuacionVioladaException(deporte,
                "validar(...) rechazo un marcador valido 3-0 - violacion de contrato LSP");
        }
        var puntos = implementacion.calcular(resultadoPrueba);
        if (puntos == null) {
            throw new ReglaPuntuacionVioladaException(deporte,
                "calcular(...) devolvio null - violacion de postcondicion LSP");
        }
        if (puntos.local() < 0 || puntos.visitante() < 0) {
            throw new ReglaPuntuacionVioladaException(deporte,
                "calcular(...) devolvio puntos negativos - violacion de postcondicion LSP");
        }
    }
}
