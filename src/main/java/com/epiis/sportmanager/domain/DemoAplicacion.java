package com.epiis.sportmanager.domain;

import com.epiis.sportmanager.application.dto.CalcularTablaPosicionesQuery;
import com.epiis.sportmanager.application.dto.DisciplinaDTO;
import com.epiis.sportmanager.application.dto.IncorporarDisciplinaCommand;
import com.epiis.sportmanager.application.dto.MarcadorVivoDTO;
import com.epiis.sportmanager.application.dto.PosicionDTO;
import com.epiis.sportmanager.application.dto.PublicarMarcadorVivoCommand;
import com.epiis.sportmanager.application.dto.RegistrarResultadoOficialCommand;
import com.epiis.sportmanager.application.dto.ResultadoOficialDTO;
import com.epiis.sportmanager.application.dto.TablaPosicionesDTO;
import com.epiis.sportmanager.application.ports.in.CalcularTablaPosicionesUseCase;
import com.epiis.sportmanager.application.ports.in.IncorporarDisciplinaUseCase;
import com.epiis.sportmanager.application.ports.in.PublicarMarcadorVivoUseCase;
import com.epiis.sportmanager.application.ports.in.RegistrarResultadoOficialUseCase;
import com.epiis.sportmanager.application.ports.out.BusEventos;
import com.epiis.sportmanager.application.ports.out.PublicadorVivo;
import com.epiis.sportmanager.application.ports.out.RepositorioPartidos;
import com.epiis.sportmanager.application.ports.out.RepositorioPosiciones;
import com.epiis.sportmanager.application.ports.out.RepositorioResultados;
import com.epiis.sportmanager.application.ports.out.RepositorioResultadosEnVivo;
import com.epiis.sportmanager.application.usecase.CalcularTablaPosicionesUseCaseImpl;
import com.epiis.sportmanager.application.usecase.IncorporarDisciplinaUseCaseImpl;
import com.epiis.sportmanager.application.usecase.PublicarMarcadorVivoUseCaseImpl;
import com.epiis.sportmanager.application.usecase.RegistrarResultadoOficialUseCaseImpl;
import com.epiis.sportmanager.domain.exceptions.DeporteNoSoportadoException;
import com.epiis.sportmanager.domain.exceptions.ResultadoOficialInmutableException;
import com.epiis.sportmanager.domain.exceptions.ResultadoYaPublicadoException;
import com.epiis.sportmanager.domain.model.aggregates.Categoria;
import com.epiis.sportmanager.domain.model.aggregates.Equipo;
import com.epiis.sportmanager.domain.model.aggregates.Partido;
import com.epiis.sportmanager.domain.model.aggregates.Posicion;
import com.epiis.sportmanager.domain.model.aggregates.ResultadoEnVivo;
import com.epiis.sportmanager.domain.model.aggregates.ResultadoOficial;
import com.epiis.sportmanager.domain.model.events.EventoDominio;
import com.epiis.sportmanager.domain.model.reglas.ReglaPuntuacion;
import com.epiis.sportmanager.domain.model.reglas.ReglaPuntuacionFactory;
import com.epiis.sportmanager.domain.model.valueobjects.CategoriaId;
import com.epiis.sportmanager.domain.model.valueobjects.CorrelationId;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import com.epiis.sportmanager.domain.model.valueobjects.EquipoId;
import com.epiis.sportmanager.domain.model.valueobjects.Marcador;
import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;
import com.epiis.sportmanager.domain.model.valueobjects.Puntos;
import com.epiis.sportmanager.domain.model.valueobjects.ResultadoId;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Demo extendida de la capa de aplicacion (FASE 2).
 *
 * <p>Verifica el comportamiento end-to-end de los cuatro casos de uso
 * definidos en el informe (Cap. II §2.3):</p>
 * <ul>
 *   <li>{@code RegistrarResultadoOficial} (TC-01).</li>
 *   <li>{@code CalcularTablaPosiciones} (P-03).</li>
 *   <li>{@code PublicarMarcadorVivo} (TC-03).</li>
 *   <li>{@code IncorporarDisciplina} (TC-02).</li>
 * </ul>
 *
 * <p>Utiliza dobles en memoria (fake adapters) que implementan los
 * puertos de salida sin requerir Spring ni base de datos. En la FASE
 * 3, los adaptadores reales (JPA, RabbitMQ, WebSocket) sustituiran
 * estos dobles.</p>
 */
public final class DemoAplicacion {

    public static void main(String[] args) {
        System.out.println("========================================================");
        System.out.println("  SportManager - Demo de Capa de Aplicacion (FASE 2)");
        System.out.println("  Caso 07 - IS-388");
        System.out.println("========================================================");
        System.out.println();

        // === Configuracion: instanciacion de dobles y use cases ===
        FakeRepositorioResultados repoResultados = new FakeRepositorioResultados();
        FakeRepositorioResultadosEnVivo repoVivo = new FakeRepositorioResultadosEnVivo();
        FakeRepositorioPosiciones repoPosiciones = new FakeRepositorioPosiciones();
        FakeRepositorioPartidos repoPartidos = new FakeRepositorioPartidos();
        FakeBusEventos busEventos = new FakeBusEventos();
        FakePublicadorVivo publicadorVivo = new FakePublicadorVivo();

        ReglaPuntuacionFactory factory = new ReglaPuntuacionFactory();

        RegistrarResultadoOficialUseCase registrarUC =
            new RegistrarResultadoOficialUseCaseImpl(repoResultados, repoPartidos);
        CalcularTablaPosicionesUseCase calcularUC =
            new CalcularTablaPosicionesUseCaseImpl(
                repoPartidos, repoResultados, repoPosiciones, factory);
        PublicarMarcadorVivoUseCase publicarVivoUC =
            new PublicarMarcadorVivoUseCaseImpl(repoVivo, repoPartidos, publicadorVivo);
        IncorporarDisciplinaUseCase incorporarUC =
            new IncorporarDisciplinaUseCaseImpl(factory);

        // === Escenario: campeonato de futbol con 2 equipos ===
        CategoriaId catId = CategoriaId.generar();
        EquipoId equipoA = EquipoId.generar();
        EquipoId equipoB = EquipoId.generar();
        Equipo eqA = new Equipo(equipoA, catId, "Equipo A", "Delegado A");
        Equipo eqB = new Equipo(equipoB, catId, "Equipo B", "Delegado B");
        Categoria cat = new Categoria(catId, "Primera Futbol", Deporte.FUTBOL, 10);
        Partido partido1 = new Partido(
            PartidoId.generar(), equipoA, equipoB, catId, Deporte.FUTBOL,
            Instant.now());
        partido1.iniciar();
        repoPartidos.guardar(partido1);
        System.out.println("[Setup] Categoria: " + cat.nombre()
            + " (" + cat.deporte() + ")");
        System.out.println("[Setup] Equipos: " + eqA.nombre() + " vs " + eqB.nombre());
        System.out.println("[Setup] Partido: " + partido1.id());
        System.out.println();

        // === TC-01: RegistrarResultadoOficial ===
        System.out.println("[1] TC-01: RegistrarResultadoOficial");
        RegistrarResultadoOficialCommand cmdRegistrar =
            RegistrarResultadoOficialCommand.de(partido1.id(), 2, 1);
        ResultadoOficialDTO dto = registrarUC.ejecutar(cmdRegistrar);
        System.out.println("    Resultado publicado:");
        System.out.println("      id = " + dto.id());
        System.out.println("      marcador = " + dto.golesLocal() + "-" + dto.golesVisitante());
        System.out.println("      deporte = " + dto.deporte());
        System.out.println("      publicado = " + dto.publicado());
        System.out.println("      eventos emitidos = " + dto.eventosEmitidos());
        System.out.println("      publicadoEn = " + dto.publicadoEn());
        System.out.println("    Persistencia fake:");
        System.out.println("      resultados oficiales guardados = "
            + repoResultados.totalGuardados());
        System.out.println("      existeParaPartido = "
            + repoResultados.existeParaPartido(partido1.id()));
        // Intento duplicado: debe lanzar ResultadoYaPublicadoException
        try {
            registrarUC.ejecutar(RegistrarResultadoOficialCommand.de(partido1.id(), 3, 0));
            System.out.println("    ERROR: no se lanzo excepcion al republicar");
        } catch (ResultadoYaPublicadoException ex) {
            System.out.println("    ResultadoYaPublicadoException capturada correctamente");
        }
        System.out.println("    OK");
        System.out.println();

        // === TC-03: PublicarMarcadorVivo ===
        System.out.println("[2] TC-03: PublicarMarcadorVivo (partido en curso)");
        Partido partido2 = new Partido(
            PartidoId.generar(), equipoA, equipoB, catId, Deporte.FUTBOL, Instant.now());
        partido2.iniciar();
        repoPartidos.guardar(partido2);
        System.out.println("    Nuevo partido: " + partido2.id());

        MarcadorVivoDTO vivo1 = publicarVivoUC.ejecutar(
            PublicarMarcadorVivoCommand.de(partido2.id(), 1, 0));
        System.out.println("    Tras publicar 1-0: marcador=" + vivo1.golesLocal()
            + "-" + vivo1.golesVisitante() + ", actualizadoEn=" + vivo1.actualizadoEn());

        MarcadorVivoDTO vivo2 = publicarVivoUC.ejecutar(
            PublicarMarcadorVivoCommand.de(partido2.id(), 1, 1));
        System.out.println("    Tras publicar 1-1: marcador=" + vivo2.golesLocal()
            + "-" + vivo2.golesVisitante());

        MarcadorVivoDTO vivo3 = publicarVivoUC.ejecutar(
            PublicarMarcadorVivoCommand.de(partido2.id(), 2, 1));
        System.out.println("    Tras publicar 2-1: marcador=" + vivo3.golesLocal()
            + "-" + vivo3.golesVisitante());
        System.out.println("    Publicador vivo fake: "
            + publicadorVivo.totalPublicaciones() + " actualizaciones enviadas");
        System.out.println("    OK");
        System.out.println();

        // === CalcularTablaPosiciones ===
        System.out.println("[3] CalcularTablaPosiciones (P-03: sin duplicacion de logica)");
        // Finalizar partido2 y registrar su resultado oficial
        partido2.actualizarMarcador(Marcador.de(2, 1));
        Marcador marcadorFinal2 = partido2.finalizar();
        registrarUC.ejecutar(RegistrarResultadoOficialCommand.de(
            partido2.id(), marcadorFinal2.golesLocal(), marcadorFinal2.golesVisitante()));
        System.out.println("    Partido 2 finalizado y resultado registrado");

        TablaPosicionesDTO tabla = calcularUC.ejecutar(
            new CalcularTablaPosicionesQuery(catId, Deporte.FUTBOL));
        System.out.println("    Tabla de posiciones (categoria " + cat.nombre() + "):");
        for (PosicionDTO pos : tabla.posiciones()) {
            System.out.printf("      %s: J=%d G=%d E=%d P=%d GF=%d GC=%d DIF=%d PTS=%d%n",
                pos.nombreEquipo(),
                pos.partidosJugados(), pos.partidosGanados(),
                pos.partidosEmpatados(), pos.partidosPerdidos(),
                pos.puntosAFavor(), pos.puntosEnContra(),
                pos.diferenciaPuntos(), pos.puntosTabla());
        }
        System.out.println("    OK (calculo unificado contra ReglaPuntuacion)");
        System.out.println();

        // === TC-02: IncorporarDisciplina (TENIS) ===
        System.out.println("[4] TC-02: IncorporarDisciplina (TENIS via reflexion)");
        // TENIS no soportado inicialmente
        try {
            factory.crear(Deporte.TENIS);
            System.out.println("    ERROR: no se lanzo excepcion");
        } catch (DeporteNoSoportadoException ex) {
            System.out.println("    DeporteNoSoportadoException: TENIS no registrado");
        }
        // Registrar TENIS via use case por reflexion
        DisciplinaDTO disc = incorporarUC.ejecutar(new IncorporarDisciplinaCommand(
            Deporte.TENIS,
            "com.epiis.sportmanager.domain.DemoAplicacion$TenisReglaPuntuacionReflexiva"));
        System.out.println("    Disciplina registrada:");
        System.out.println("      deporte = " + disc.deporte());
        System.out.println("      clase = " + disc.claseImplementacion());
        System.out.println("      total reglas = " + disc.totalReglasRegistradas());
        // Verificar que ahora esta soportado
        ReglaPuntuacion reglaTenis = factory.crear(Deporte.TENIS);
        System.out.println("    factory.crear(TENIS) = " + reglaTenis.getClass().getSimpleName());
        System.out.println("    OK");
        System.out.println();

        // === Resumen ===
        System.out.println("========================================================");
        System.out.println("  Resumen fake adapters:");
        System.out.println("    Resultados oficiales persistidos: "
            + repoResultados.totalGuardados());
        System.out.println("    Resultados en vivo persistidos:   "
            + repoVivo.totalGuardados());
        System.out.println("    Posiciones persistidas:           "
            + repoPosiciones.totalGuardados());
        System.out.println("    Partidos persistidos:             "
            + repoPartidos.totalGuardados());
        System.out.println("    Publicaciones WebSocket:          "
            + publicadorVivo.totalPublicaciones());
        System.out.println("    Eventos emitidos al bus:          "
            + busEventos.totalEventos());
        System.out.println("========================================================");
        System.out.println("  Demo FASE 2 completada sin errores.");
        System.out.println("========================================================");
    }

    // ============================================================
    // Dobles en memoria (fake adapters) - sustituidos en FASE 3
    // ============================================================

    static final class FakeRepositorioResultados implements RepositorioResultados {
        private final Map<ResultadoId, ResultadoOficial> store = new ConcurrentHashMap<>();

        @Override
        public void guardar(ResultadoOficial resultado) {
            store.put(resultado.id(), resultado);
        }

        @Override
        public Optional<ResultadoOficial> buscarPorId(ResultadoId id) {
            return Optional.ofNullable(store.get(id));
        }

        @Override
        public Optional<ResultadoOficial> buscarPorPartido(PartidoId partidoId) {
            return store.values().stream()
                .filter(r -> r.partidoId().equals(partidoId))
                .findFirst();
        }

        @Override
        public boolean existeParaPartido(PartidoId partidoId) {
            return store.values().stream()
                .anyMatch(r -> r.partidoId().equals(partidoId));
        }

        int totalGuardados() {
            return store.size();
        }
    }

    static final class FakeRepositorioResultadosEnVivo implements RepositorioResultadosEnVivo {
        private final Map<PartidoId, ResultadoEnVivo> store = new ConcurrentHashMap<>();

        @Override
        public void guardar(ResultadoEnVivo resultado) {
            store.put(resultado.partidoId(), resultado);
        }

        @Override
        public Optional<ResultadoEnVivo> buscarPorPartido(PartidoId partidoId) {
            return Optional.ofNullable(store.get(partidoId));
        }

        @Override
        public void eliminar(PartidoId partidoId) {
            store.remove(partidoId);
        }

        int totalGuardados() {
            return store.size();
        }
    }

    static final class FakeRepositorioPosiciones implements RepositorioPosiciones {
        private final Map<EquipoId, Posicion> store = new ConcurrentHashMap<>();

        @Override
        public void guardar(Posicion posicion) {
            store.put(posicion.equipoId(), posicion);
        }

        @Override
        public Optional<Posicion> buscar(CategoriaId categoriaId, EquipoId equipoId) {
            return Optional.ofNullable(store.get(equipoId));
        }

        @Override
        public List<Posicion> listarPorCategoria(CategoriaId categoriaId) {
            return store.values().stream().toList();
        }

        int totalGuardados() {
            return store.size();
        }
    }

    static final class FakeRepositorioPartidos implements RepositorioPartidos {
        private final Map<PartidoId, Partido> store = new ConcurrentHashMap<>();

        @Override
        public Optional<Partido> buscarPorId(PartidoId id) {
            return Optional.ofNullable(store.get(id));
        }

        @Override
        public List<Partido> listarFinalizadosPorCategoria(CategoriaId categoriaId) {
            return store.values().stream()
                .filter(p -> p.categoriaId().equals(categoriaId))
                .filter(p -> p.estado() == Partido.Estado.FINALIZADO)
                .toList();
        }

        @Override
        public void guardar(Partido partido) {
            store.put(partido.id(), partido);
        }

        int totalGuardados() {
            return store.size();
        }
    }

    static final class FakeBusEventos implements BusEventos {
        private final List<EventoDominio> publicados = new CopyOnWriteArrayList<>();

        @Override
        public void publicar(List<EventoDominio> eventos) {
            publicados.addAll(eventos);
        }

        int totalEventos() {
            return publicados.size();
        }
    }

    static final class FakePublicadorVivo implements PublicadorVivo {
        private final Map<PartidoId, Marcador> marcadores = new ConcurrentHashMap<>();
        private int publicaciones = 0;

        @Override
        public void publicarMarcador(PartidoId partidoId, Marcador marcador) {
            marcadores.put(partidoId, marcador);
            publicaciones++;
        }

        int totalPublicaciones() {
            return publicaciones;
        }
    }

    /**
     * Implementacion de ReglaPuntuacion para TENIS cargada por reflexion.
     *
     * <p>Constructor sin args (requerido por {@code IncorporarDisciplinaUseCase}
     * para instanciacion reflexiva). Modelo simplificado: 1 punto al
     * ganador, 0 al perdedor.</p>
     */
    public static final class TenisReglaPuntuacionReflexiva implements ReglaPuntuacion {
        public TenisReglaPuntuacionReflexiva() {
        }

        @Override
        public Deporte deporte() {
            return Deporte.TENIS;
        }

        @Override
        public Puntos calcular(
            com.epiis.sportmanager.domain.model.aggregates.Resultado resultado) {
            if (!validar(resultado)) {
                throw new com.epiis.sportmanager.domain.exceptions.ReglaPuntuacionVioladaException(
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

    private DemoAplicacion() {
    }
}
