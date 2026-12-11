package com.epiis.sportmanager.domain.model.reglas;

import com.epiis.sportmanager.domain.exceptions.DeporteNoSoportadoException;
import com.epiis.sportmanager.domain.exceptions.ReglaPuntuacionVioladaException;
import com.epiis.sportmanager.domain.model.aggregates.ResultadoEnVivo;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import com.epiis.sportmanager.domain.model.valueobjects.Marcador;
import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;
import com.epiis.sportmanager.domain.model.valueobjects.Puntos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * TC-02 (Cap. III Tabla 6): Regla de puntuacion nueva respeta contrato
 * LSP de ReglaPuntuacion.
 *
 * <p>Precondiciones: clase TenisReglaPuntuacion implementada, Factory
 * actualizado, partido de tenis registrado.</p>
 *
 * <p>Entrada: invocar {@code factory.crear(TENIS)} y
 * {@code regla.calcular(resultado)} con marcador 6-4, 6-3.</p>
 *
 * <p>Resultado esperado:</p>
 * <ul>
 *   <li>Devuelve Puntos sin lanzar excepcion.</li>
 *   <li>Cumple postcondiciones del supertype: no negativo, no nulo.</li>
 *   <li>El resultado es observable y consistente con
 *       FutbolReglaPuntuacion en misma interfaz.</li>
 * </ul>
 *
 * <p>Tipo: Unitaria + contrato.</p>
 */
@DisplayName("TC-02: LSP al incorporar disciplina nueva (TENIS)")
class ReglaPuntuacionLspTest {

    @Test
    @DisplayName("Factory crea FutbolReglaPuntuacion para FUTBOL")
    void factory_creaReglaFutbol() {
        ReglaPuntuacionFactory factory = new ReglaPuntuacionFactory();
        ReglaPuntuacion regla = factory.crear(Deporte.FUTBOL);

        assertThat(regla).isInstanceOf(FutbolReglaPuntuacion.class);
        assertThat(regla.deporte()).isEqualTo(Deporte.FUTBOL);
    }

    @Test
    @DisplayName("Factory crea VoleibolReglaPuntuacion para VOLEIBOL")
    void factory_creaReglaVoleibol() {
        ReglaPuntuacionFactory factory = new ReglaPuntuacionFactory();
        ReglaPuntuacion regla = factory.crear(Deporte.VOLEIBOL);

        assertThat(regla).isInstanceOf(VoleibolReglaPuntuacion.class);
        assertThat(regla.deporte()).isEqualTo(Deporte.VOLEIBOL);
    }

    @Test
    @DisplayName("Factory lanza DeporteNoSoportadoException para TENIS antes de registro")
    void factory_lanzaExcepcionParaTenisNoRegistrado() {
        ReglaPuntuacionFactory factory = new ReglaPuntuacionFactory();

        assertThatThrownBy(() -> factory.crear(Deporte.TENIS))
            .isInstanceOf(DeporteNoSoportadoException.class)
            .hasMessageContaining("TENIS");
    }

    @Test
    @DisplayName("Registrar TenisReglaPuntuacion en runtime permite crear sin tocar consumidores (OCP)")
    void registrarPermiteCrearSinModificarConsumidores() {
        ReglaPuntuacionFactory factory = new ReglaPuntuacionFactory();
        assertThat(factory.soporta(Deporte.TENIS)).isFalse();

        factory.registrar(new TenisReglaPuntuacionTestImpl());

        assertThat(factory.soporta(Deporte.TENIS)).isTrue();
        assertThat(factory.totalReglasRegistradas()).isEqualTo(3);
        ReglaPuntuacion regla = factory.crear(Deporte.TENIS);
        assertThat(regla).isInstanceOf(TenisReglaPuntuacionTestImpl.class);
    }

    @Test
    @DisplayName("TC-02 core: regla.calcular(resultado) devuelve Puntos no negativo (LSP)")
    void calcular_devuelvePuntosNoNegativo() {
        ReglaPuntuacionFactory factory = new ReglaPuntuacionFactory();
        factory.registrar(new TenisReglaPuntuacionTestImpl());
        ReglaPuntuacion reglaTenis = factory.crear(Deporte.TENIS);

        ResultadoEnVivo resultado = ResultadoEnVivo.crear(
            PartidoId.generar(), Deporte.TENIS, Marcador.de(6, 4));

        Puntos puntos = reglaTenis.calcular(resultado);

        assertThat(puntos).isNotNull();
        assertThat(puntos.local()).isNotNegative();
        assertThat(puntos.visitante()).isNotNegative();
    }

    @Test
    @DisplayName("Postcondicion LSP: todas las implementaciones devuelven Puntos validos")
    void todasLasImplementacionesRespetanContrato() {
        ReglaPuntuacionFactory factory = new ReglaPuntuacionFactory();
        factory.registrar(new TenisReglaPuntuacionTestImpl());

        for (Deporte deporte : Deporte.values()) {
            ReglaPuntuacion regla = factory.crear(deporte);
            ResultadoEnVivo resultado = ResultadoEnVivo.crear(
                PartidoId.generar(), deporte, marcadorDePrueba(deporte));

            Puntos puntos = regla.calcular(resultado);

            assertThat(puntos).isNotNull();
            assertThat(puntos.local()).isNotNegative();
            assertThat(puntos.visitante()).isNotNegative();
        }
    }

    @Test
    @DisplayName("Futbol: victoria local 2-1 otorga 3-0")
    void futbol_victoriaLocalOtorga3_0() {
        ReglaPuntuacion regla = new FutbolReglaPuntuacion();
        ResultadoEnVivo resultado = ResultadoEnVivo.crear(
            PartidoId.generar(), Deporte.FUTBOL, Marcador.de(2, 1));

        Puntos puntos = regla.calcular(resultado);

        assertThat(puntos.local()).isEqualTo(3);
        assertThat(puntos.visitante()).isEqualTo(0);
    }

    @Test
    @DisplayName("Futbol: empate 1-1 otorga 1-1")
    void futbol_empateOtorga1_1() {
        ReglaPuntuacion regla = new FutbolReglaPuntuacion();
        ResultadoEnVivo resultado = ResultadoEnVivo.crear(
            PartidoId.generar(), Deporte.FUTBOL, Marcador.de(1, 1));

        Puntos puntos = regla.calcular(resultado);

        assertThat(puntos.local()).isEqualTo(1);
        assertThat(puntos.visitante()).isEqualTo(1);
    }

    @Test
    @DisplayName("Voleibol: 3-0 otorga 3-0")
    void voleibol_3_0_otorga3_0() {
        ReglaPuntuacion regla = new VoleibolReglaPuntuacion();
        ResultadoEnVivo resultado = ResultadoEnVivo.crear(
            PartidoId.generar(), Deporte.VOLEIBOL, Marcador.de(3, 0));

        Puntos puntos = regla.calcular(resultado);

        assertThat(puntos.local()).isEqualTo(3);
        assertThat(puntos.visitante()).isEqualTo(0);
    }

    @Test
    @DisplayName("Voleibol: 3-2 otorga 2-1")
    void voleibol_3_2_otorga2_1() {
        ReglaPuntuacion regla = new VoleibolReglaPuntuacion();
        ResultadoEnVivo resultado = ResultadoEnVivo.crear(
            PartidoId.generar(), Deporte.VOLEIBOL, Marcador.de(3, 2));

        Puntos puntos = regla.calcular(resultado);

        assertThat(puntos.local()).isEqualTo(2);
        assertThat(puntos.visitante()).isEqualTo(1);
    }

    @Test
    @DisplayName("Voleibol: marcador 4-3 invalido lanza ReglaPuntuacionVioladaException")
    void voleibol_marcadorInvalidoLanzaExcepcion() {
        ReglaPuntuacion regla = new VoleibolReglaPuntuacion();
        ResultadoEnVivo resultado = ResultadoEnVivo.crear(
            PartidoId.generar(), Deporte.VOLEIBOL, Marcador.de(4, 3));

        assertThatThrownBy(() -> regla.calcular(resultado))
            .isInstanceOf(ReglaPuntuacionVioladaException.class);
    }

    private Marcador marcadorDePrueba(Deporte deporte) {
        return switch (deporte) {
            case FUTBOL -> Marcador.de(2, 1);
            case VOLEIBOL -> Marcador.de(3, 0);
            case TENIS -> Marcador.de(6, 4);
        };
    }

    /**
     * Implementacion de TENIS para el test (separada de la del DemoAplicacion
     * para mantener el test aislado del codigo de demostracion).
     */
    static final class TenisReglaPuntuacionTestImpl implements ReglaPuntuacion {
        @Override
        public Deporte deporte() {
            return Deporte.TENIS;
        }

        @Override
        public Puntos calcular(
            com.epiis.sportmanager.domain.model.aggregates.Resultado resultado) {
            if (!validar(resultado)) {
                throw new ReglaPuntuacionVioladaException(
                    Deporte.TENIS, "marcador invalido: " + resultado.marcador());
            }
            Marcador m = resultado.marcador();
            return m.ganaLocal() ? Puntos.de(1, 0) : Puntos.de(0, 1);
        }

        @Override
        public boolean validar(
            com.epiis.sportmanager.domain.model.aggregates.Resultado resultado) {
            if (resultado == null || resultado.marcador() == null) {
                return false;
            }
            Marcador m = resultado.marcador();
            return m.golesLocal() >= 0 && m.golesVisitante() >= 0
                && m.golesLocal() != m.golesVisitante();
        }
    }
}
