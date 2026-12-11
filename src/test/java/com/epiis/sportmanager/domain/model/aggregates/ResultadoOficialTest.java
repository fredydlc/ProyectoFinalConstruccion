package com.epiis.sportmanager.domain.model.aggregates;

import com.epiis.sportmanager.domain.exceptions.ResultadoOficialInmutableException;
import com.epiis.sportmanager.domain.exceptions.ResultadoYaPublicadoException;
import com.epiis.sportmanager.domain.model.events.EventoDominio;
import com.epiis.sportmanager.domain.model.events.ResultadoOficialPublicado;
import com.epiis.sportmanager.domain.model.valueobjects.CorrelationId;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import com.epiis.sportmanager.domain.model.valueobjects.Marcador;
import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * TC-01 (Cap. III Tabla 6): Publicacion de resultado oficial es
 * irreversible y trazable.
 *
 * <p>Caso de prueba critico alineado a la restriccion de negocio del
 * caso SportManager: "no modificar resultados oficiales sin
 * autorizacion ni historial".</p>
 *
 * <p>Precondiciones: partido finalizado, marcador validado por arbitro,
 * ResultadoEnVivo existe.</p>
 *
 * <p>Entrada: invocar {@code RegistrarResultadoOficial} con idPartido y
 * marcador final.</p>
 *
 * <p>Resultado esperado:</p>
 * <ul>
 *   <li>Se crea ResultadoOficial inmutable.</li>
 *   <li>Se emite evento ResultadoOficialPublicado.</li>
 *   <li>Ninguna invocacion posterior puede modificar el estado.</li>
 *   <li>El evento queda en log append-only con correlation ID.</li>
 * </ul>
 *
 * <p>Tipo: Integracion + contrato (aqui la parte unitaria del agregado;
 * la parte de integracion con repositorio se cubre en
 * {@code RegistrarResultadoOficialUseCaseTest}).</p>
 */
@DisplayName("TC-01: ResultadoOficial inmutable tras publicacion")
class ResultadoOficialTest {

    @Test
    @DisplayName("publicar() crea instancia inmutable y emite ResultadoOficialPublicado")
    void publicar_creaInstanciaInmutableYEmiteEvento() {
        PartidoId partidoId = PartidoId.generar();
        Marcador marcadorFinal = Marcador.de(2, 1);
        CorrelationId correlationId = CorrelationId.generar();

        ResultadoOficial resultado = ResultadoOficial.publicar(
            partidoId, Deporte.FUTBOL, marcadorFinal, correlationId);

        assertThat(resultado.id()).isNotNull();
        assertThat(resultado.partidoId()).isEqualTo(partidoId);
        assertThat(resultado.deporte()).isEqualTo(Deporte.FUTBOL);
        assertThat(resultado.marcador()).isEqualTo(marcadorFinal);
        assertThat(resultado.publicado()).isTrue();
        assertThat(resultado.version().valor()).isZero();
    }

    @Test
    @DisplayName("publicar() emite exactamente un evento ResultadoOficialPublicado con correlationId")
    void publicar_emiteEventoConCorrelationId() {
        CorrelationId correlationId = CorrelationId.generar();

        ResultadoOficial resultado = ResultadoOficial.publicar(
            PartidoId.generar(), Deporte.FUTBOL, Marcador.de(1, 0), correlationId);

        List<EventoDominio> eventos = resultado.eventos();
        assertThat(eventos).hasSize(1);
        EventoDominio evento = eventos.get(0);
        assertThat(evento).isInstanceOf(ResultadoOficialPublicado.class);
        assertThat(evento.correlationId()).isEqualTo(correlationId);
        assertThat(evento.ocurridoEn()).isNotNull();
        assertThat(evento.tipo()).isEqualTo("ResultadoOficialPublicado");
        ResultadoOficialPublicado publicado = (ResultadoOficialPublicado) evento;
        assertThat(publicado.marcadorFinal()).isEqualTo(Marcador.de(1, 0));
        assertThat(publicado.deporte()).isEqualTo(Deporte.FUTBOL);
    }

    @Test
    @DisplayName("publicar() segunda vez lanza ResultadoYaPublicadoException")
    void publicar_segundaVezLanzaExcepcion() {
        ResultadoOficial resultado = ResultadoOficial.publicar(
            PartidoId.generar(), Deporte.FUTBOL, Marcador.de(2, 1), CorrelationId.generar());

        assertThatThrownBy(() -> resultado.publicar(CorrelationId.generar()))
            .isInstanceOf(ResultadoYaPublicadoException.class)
            .hasMessageContaining("ya fue publicado");
    }

    @Test
    @DisplayName("actualizarMarcador() lanza ResultadoOficialInmutableException")
    void actualizarMarcador_lanzaExcepcionInmutable() {
        ResultadoOficial resultado = ResultadoOficial.publicar(
            PartidoId.generar(), Deporte.FUTBOL, Marcador.de(2, 1), CorrelationId.generar());

        assertThatThrownBy(() -> resultado.actualizarMarcador(
            Marcador.de(3, 1), CorrelationId.generar()))
            .isInstanceOf(ResultadoOficialInmutableException.class)
            .hasMessageContaining("inmutable");
    }

    @Test
    @DisplayName("reconstruir() hidrata agregado sin emitir eventos nuevos")
    void reconstruir_hidataSinEventosNuevos() {
        PartidoId partidoId = PartidoId.generar();
        com.epiis.sportmanager.domain.model.valueobjects.ResultadoId id =
            com.epiis.sportmanager.domain.model.valueobjects.ResultadoId.generar();
        com.epiis.sportmanager.domain.model.valueobjects.Version version =
            new com.epiis.sportmanager.domain.model.valueobjects.Version(5L);

        ResultadoOficial reconstruido = ResultadoOficial.reconstruir(
            id, partidoId, Deporte.VOLEIBOL, Marcador.de(3, 2), version);

        assertThat(reconstruido.id()).isEqualTo(id);
        assertThat(reconstruido.partidoId()).isEqualTo(partidoId);
        assertThat(reconstruido.deporte()).isEqualTo(Deporte.VOLEIBOL);
        assertThat(reconstruido.marcador()).isEqualTo(Marcador.de(3, 2));
        assertThat(reconstruido.publicado()).isTrue();
        assertThat(reconstruido.version()).isEqualTo(version);
        assertThat(reconstruido.eventos()).isEmpty();
    }

    @Test
    @DisplayName("extraerEventos() vacia la lista interna tras extraccion")
    void extraerEventos_vaciaListaInterna() {
        ResultadoOficial resultado = ResultadoOficial.publicar(
            PartidoId.generar(), Deporte.FUTBOL, Marcador.de(1, 0), CorrelationId.generar());

        List<EventoDominio> extraidos = resultado.extraerEventos();
        assertThat(extraidos).hasSize(1);
        assertThat(resultado.eventos()).isEmpty();
        assertThat(resultado.extraerEventos()).isEmpty();
    }
}
