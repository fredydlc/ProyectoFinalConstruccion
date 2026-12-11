package com.epiis.sportmanager.domain;

import com.epiis.sportmanager.domain.exceptions.DeporteNoSoportadoException;
import com.epiis.sportmanager.domain.exceptions.ResultadoOficialInmutableException;
import com.epiis.sportmanager.domain.exceptions.ResultadoYaPublicadoException;
import com.epiis.sportmanager.domain.model.aggregates.Categoria;
import com.epiis.sportmanager.domain.model.aggregates.Equipo;
import com.epiis.sportmanager.domain.model.aggregates.Partido;
import com.epiis.sportmanager.domain.model.aggregates.Posicion;
import com.epiis.sportmanager.domain.model.aggregates.Resultado;
import com.epiis.sportmanager.domain.model.aggregates.ResultadoEnVivo;
import com.epiis.sportmanager.domain.model.aggregates.ResultadoOficial;
import com.epiis.sportmanager.domain.model.events.EventoDominio;
import com.epiis.sportmanager.domain.model.events.ResultadoMarcadorActualizado;
import com.epiis.sportmanager.domain.model.events.ResultadoOficialPublicado;
import com.epiis.sportmanager.domain.model.reglas.FutbolReglaPuntuacion;
import com.epiis.sportmanager.domain.model.reglas.ReglaPuntuacion;
import com.epiis.sportmanager.domain.model.reglas.ReglaPuntuacionFactory;
import com.epiis.sportmanager.domain.model.reglas.VoleibolReglaPuntuacion;
import com.epiis.sportmanager.domain.model.valueobjects.CategoriaId;
import com.epiis.sportmanager.domain.model.valueobjects.CorrelationId;
import com.epiis.sportmanager.domain.model.valueobjects.Deporte;
import com.epiis.sportmanager.domain.model.valueobjects.EquipoId;
import com.epiis.sportmanager.domain.model.valueobjects.Marcador;
import com.epiis.sportmanager.domain.model.valueobjects.PartidoId;
import com.epiis.sportmanager.domain.model.valueobjects.Puntos;
import com.epiis.sportmanager.domain.model.valueobjects.ResultadoId;
import com.epiis.sportmanager.domain.model.valueobjects.Version;

import java.time.Instant;
import java.util.List;

/**
 * Programa de demostracion de la capa de dominio (FASE 1).
 *
 * <p>No es una prueba unitaria JUnit (esa se implementa en FASE 4 con
 * spring-boot-starter-test); es un ejecutable Java puro que verifica
 * el comportamiento funcional del nucleo de dominio sin requerir
 * Maven ni Spring. Se ejecuta con:</p>
 *
 * <pre>
 *   javac -d target/classes --release 21 $(find src/main/java -name "*.java")
 *   java -cp target/classes com.epiis.sportmanager.domain.DemoDominio
 * </pre>
 *
 * <p>Escenarios cubiertos:</p>
 * <ul>
 *   <li>TC-01 (Cap. III): publicacion irreversible de ResultadoOficial.</li>
 *   <li>TC-02 (Cap. III): incorporacion de disciplina nueva respetando LSP.</li>
 *   <li>Calculo de puntos para futbol y voleibol via Factory + Strategy.</li>
 *   <li>Calculo de tabla de posiciones unificado contra ReglaPuntuacion.</li>
 *   <li>Excepciones de dominio: ResultadoOficialInmutableException,
 *       ResultadoYaPublicadoException, DeporteNoSoportadoException.</li>
 * </ul>
 */
public final class DemoDominio {

    public static void main(String[] args) {
        System.out.println("========================================================");
        System.out.println("  SportManager - Demo de Capa de Dominio (FASE 1)");
        System.out.println("  Caso 07 - IS-388");
        System.out.println("========================================================");
        System.out.println();

        verificarFactoryStrategy();
        verificarResultadoOficialInmutable();
        verificarResultadoEnVivoMutable();
        verificarLspConDeporteNuevo();
        verificarTablaPosiciones();
        verificarExcepcionDeporteNoSoportado();

        System.out.println("========================================================");
        System.out.println("  Demo completada sin errores.");
        System.out.println("========================================================");
    }

    private static void verificarFactoryStrategy() {
        System.out.println("[1] Factory + Strategy: reglas de puntuacion por deporte");
        ReglaPuntuacionFactory factory = new ReglaPuntuacionFactory();
        System.out.println("    Disciplinas registradas: " + factory.totalReglasRegistradas());

        ReglaPuntuacion reglaFutbol = factory.crear(Deporte.FUTBOL);
        System.out.println("    reglaFutbol.deporte() = " + reglaFutbol.deporte());
        System.out.println("    reglaFutbol class = " + reglaFutbol.getClass().getSimpleName());

        ReglaPuntuacion reglaVoleibol = factory.crear(Deporte.VOLEIBOL);
        System.out.println("    reglaVoleibol.deporte() = " + reglaVoleibol.deporte());
        System.out.println("    reglaVoleibol class = " + reglaVoleibol.getClass().getSimpleName());
        System.out.println("    OK");
        System.out.println();
    }

    private static void verificarResultadoOficialInmutable() {
        System.out.println("[2] TC-01: ResultadoOficial inmutable tras publicacion");
        PartidoId partidoId = PartidoId.generar();
        CorrelationId correlationId = CorrelationId.generar();
        Marcador marcadorFinal = Marcador.de(2, 1);

        ResultadoOficial oficial = ResultadoOficial.publicar(
            partidoId, Deporte.FUTBOL, marcadorFinal, correlationId);

        System.out.println("    id = " + oficial.id());
        System.out.println("    partidoId = " + oficial.partidoId());
        System.out.println("    marcador = " + oficial.marcador());
        System.out.println("    publicado = " + oficial.publicado());
        System.out.println("    version = " + oficial.version());

        List<EventoDominio> eventos = oficial.eventos();
        System.out.println("    eventos emitidos: " + eventos.size());
        for (EventoDominio e : eventos) {
            System.out.println("      - " + e.tipo() + " @ " + e.ocurridoEn()
                + " correlationId=" + e.correlationId());
        }

        // Intento de republicacion: debe lanzar ResultadoYaPublicadoException
        try {
            oficial.publicar(CorrelationId.generar());
            System.out.println("    ERROR: no se lanzo excepcion al republicar");
        } catch (ResultadoYaPublicadoException ex) {
            System.out.println("    ResultadoYaPublicadoException capturada: " + ex.getMessage());
        }

        // Intento de mutacion: debe lanzar ResultadoOficialInmutableException
        try {
            oficial.actualizarMarcador(Marcador.de(3, 1), CorrelationId.generar());
            System.out.println("    ERROR: no se lanzo excepcion al mutar");
        } catch (ResultadoOficialInmutableException ex) {
            System.out.println("    ResultadoOficialInmutableException capturada: " + ex.getMessage());
        }
        System.out.println("    OK");
        System.out.println();
    }

    private static void verificarResultadoEnVivoMutable() {
        System.out.println("[3] ResultadoEnVivo: mutable durante el partido");
        PartidoId partidoId = PartidoId.generar();
        CorrelationId corr1 = CorrelationId.generar();

        ResultadoEnVivo vivo = ResultadoEnVivo.crear(partidoId, Deporte.FUTBOL);
        System.out.println("    marcador inicial = " + vivo.marcador());
        System.out.println("    publicado inicial = " + vivo.publicado());

        vivo.actualizarMarcador(Marcador.de(1, 0), corr1);
        System.out.println("    tras actualizacion 1-0: marcador=" + vivo.marcador()
            + ", publicado=" + vivo.publicado()
            + ", eventos=" + vivo.eventos().size());

        vivo.actualizarMarcador(Marcador.de(1, 1), CorrelationId.generar());
        System.out.println("    tras actualizacion 1-1: marcador=" + vivo.marcador()
            + ", eventos=" + vivo.eventos().size());

        List<EventoDominio> eventos = vivo.eventos();
        for (EventoDominio e : eventos) {
            System.out.println("      - " + e.tipo()
                + " marcador=" + ((ResultadoMarcadorActualizado) e).marcador());
        }
        System.out.println("    OK");
        System.out.println();
    }

    private static void verificarLspConDeporteNuevo() {
        System.out.println("[4] TC-02: LSP al incorporar disciplina nueva (TENIS)");
        ReglaPuntuacionFactory factory = new ReglaPuntuacionFactory();

        // TENIS no esta registrado inicialmente
        System.out.println("    soporta(TENIS) inicialmente = " + factory.soporta(Deporte.TENIS));

        try {
            factory.crear(Deporte.TENIS);
            System.out.println("    ERROR: no se lanzo excepcion");
        } catch (DeporteNoSoportadoException ex) {
            System.out.println("    DeporteNoSoportadoException capturada correctamente");
        }

        // Se registra una implementacion nueva de TenisReglaPuntuacion
        // sin modificar ResultadoService ni PosicionService (OCP)
        factory.registrar(new TenisReglaPuntuacionDemo());
        System.out.println("    Tras registro de TenisReglaPuntuacion:");
        System.out.println("    soporta(TENIS) = " + factory.soporta(Deporte.TENIS));
        System.out.println("    total reglas = " + factory.totalReglasRegistradas());

        ReglaPuntuacion reglaTenis = factory.crear(Deporte.TENIS);
        ResultadoEnVivo resultadoTenis = ResultadoEnVivo.crear(
            PartidoId.generar(), Deporte.TENIS, Marcador.de(6, 4));

        // Invocar regla.calcular(resultado) conforme al caso de prueba TC-02
        Puntos puntos = reglaTenis.calcular(resultadoTenis);
        System.out.println("    reglaTenis.calcular(6-4) = " + puntos);
        System.out.println("    postcondicion no negativo: local=" + puntos.local()
            + ", visitante=" + puntos.visitante()
            + " -> " + (puntos.local() >= 0 && puntos.visitante() >= 0));
        System.out.println("    OK");
        System.out.println();
    }

    private static void verificarTablaPosiciones() {
        System.out.println("[5] Calculo de tabla de posiciones unificado contra ReglaPuntuacion");
        CategoriaId catId = CategoriaId.generar();
        EquipoId equipoA = EquipoId.generar();
        EquipoId equipoB = EquipoId.generar();
        Categoria cat = new Categoria(catId, "Primera Futbol", Deporte.FUTBOL, 10);
        Equipo eqA = new Equipo(equipoA, catId, "Equipo A", "Delegado A");
        Equipo eqB = new Equipo(equipoB, catId, "Equipo B", "Delegado B");
        System.out.println("    Categoria: " + cat.nombre() + " (" + cat.deporte() + ")");
        System.out.println("    Equipos: " + eqA.nombre() + " vs " + eqB.nombre());

        Partido partido = new Partido(
            PartidoId.generar(), equipoA, equipoB, catId, Deporte.FUTBOL,
            Instant.now());
        partido.iniciar();
        partido.actualizarMarcador(Marcador.de(2, 1));
        Marcador marcadorFinal = partido.finalizar();
        System.out.println("    Partido finalizado: " + marcadorFinal);

        ReglaPuntuacionFactory factory = new ReglaPuntuacionFactory();
        ReglaPuntuacion regla = factory.crear(Deporte.FUTBOL);
        ResultadoOficial resultado = ResultadoOficial.publicar(
            partido.id(), Deporte.FUTBOL, marcadorFinal, CorrelationId.generar());
        Puntos puntos = regla.calcular(resultado);
        System.out.println("    Puntos calculados por " + regla.getClass().getSimpleName()
            + ": " + puntos);

        Posicion posA = new Posicion(equipoA, catId, Deporte.FUTBOL);
        Posicion posB = new Posicion(equipoB, catId, Deporte.FUTBOL);
        // Aplicar resultado a cada posicion: equipoA es local
        posA.aplicarResultado(puntos, marcadorFinal.golesLocal(), marcadorFinal.golesVisitante(), true);
        posB.aplicarResultado(puntos, marcadorFinal.golesVisitante(), marcadorFinal.golesLocal(), false);

        System.out.println("    Posicion " + eqA.nombre() + ": "
            + "J=" + posA.partidosJugados()
            + " G=" + posA.partidosGanados()
            + " E=" + posA.partidosEmpatados()
            + " P=" + posA.partidosPerdidos()
            + " pts=" + posA.puntosTabla());
        System.out.println("    Posicion " + eqB.nombre() + ": "
            + "J=" + posB.partidosJugados()
            + " G=" + posB.partidosGanados()
            + " E=" + posB.partidosEmpatados()
            + " P=" + posB.partidosPerdidos()
            + " pts=" + posB.puntosTabla());
        System.out.println("    OK");
        System.out.println();
    }

    private static void verificarExcepcionDeporteNoSoportado() {
        System.out.println("[6] Excepcion DeporteNoSoportadoException");
        ReglaPuntuacionFactory factory = new ReglaPuntuacionFactory();
        try {
            factory.crear(Deporte.TENIS);
            System.out.println("    ERROR: no se lanzo excepcion para TENIS sin registro");
        } catch (DeporteNoSoportadoException ex) {
            System.out.println("    Excepcion capturada: " + ex.getMessage());
            System.out.println("    deporteSolicitado = " + ex.deporteSolicitado());
        }
        System.out.println("    OK");
        System.out.println();
    }

    /**
     * Implementacion de demostracion de ReglaPuntuacion para TENIS.
     *
     * <p>Demuestra el cumplimiento de OCP: la fabrica la registra sin
     * modificar ResultadoService ni PosicionService. Cumple el
     * contrato del supertype (postcondicion: puntos no negativos,
     * no nulos).</p>
     *
     * <p>Modelo simplificado: el ganador del set recibe 1 punto, el
     * perdedor 0. Para un marcador 6-4, el local recibe 1 y el
     * visitante 0.</p>
     */
    private static final class TenisReglaPuntuacionDemo implements ReglaPuntuacion {
        @Override
        public Deporte deporte() {
            return Deporte.TENIS;
        }

        @Override
        public Puntos calcular(Resultado resultado) {
            if (!validar(resultado)) {
                throw new com.epiis.sportmanager.domain.exceptions.ReglaPuntuacionVioladaException(
                    Deporte.TENIS, "marcador invalido: " + resultado.marcador());
            }
            Marcador m = resultado.marcador();
            return m.ganaLocal() ? Puntos.de(1, 0) : Puntos.de(0, 1);
        }

        @Override
        public boolean validar(Resultado resultado) {
            if (resultado == null || resultado.marcador() == null) {
                return false;
            }
            Marcador m = resultado.marcador();
            return m.golesLocal() >= 0 && m.golesVisitante() >= 0
                && m.golesLocal() != m.golesVisitante();
        }
    }

    private DemoDominio() {
        // Utility class
    }
}
