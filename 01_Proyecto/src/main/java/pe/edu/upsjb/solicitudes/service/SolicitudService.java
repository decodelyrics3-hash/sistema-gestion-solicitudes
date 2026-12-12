package pe.edu.upsjb.solicitudes.service;

import pe.edu.upsjb.solicitudes.domain.*;
import pe.edu.upsjb.solicitudes.repo.*;
import pe.edu.upsjb.solicitudes.patterns.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class SolicitudService {

    private final SolicitudRepository sr;
    private final ClienteRepository cr;
    private final TecnicoRepository tr;
    private final HistorialRepository hr;

    private final List<Observador> observers;

    private final Calculadora calc = new Calculadora();

    public SolicitudService(
            SolicitudRepository sr,
            ClienteRepository cr,
            TecnicoRepository tr,
            HistorialRepository hr,
            List<Observador> observers
    ) {
        this.sr = sr;
        this.cr = cr;
        this.tr = tr;
        this.hr = hr;
        this.observers = observers;
    }

    // =====================================================
    // 1. REGISTRAR SOLICITUD
    // =====================================================

    @Transactional
    public Solicitud crear(
            Long cliente,
            Tipo tipo,
            int equipos,
            Prioridad prioridad
    ) {

        Cliente c = cr.findById(cliente)
                .orElseThrow(
                        () -> new NoSuchElementException(
                                "Cliente inexistente"
                        )
                );

        Calculadora.Desglose desglose = calc.calcular(
                tipo,
                equipos,
                prioridad,
                c.corporativo
        );

        Solicitud s = new Solicitud();

        s.cliente = c;
        s.tipo = tipo;
        s.equipos = equipos;
        s.prioridad = prioridad;

        s.costoTotal = desglose.total();

        s.estado = Estado.REGISTRADA;

        s.fechaRegistro = LocalDateTime.now();

        s.codigo = "SOL-" +
                UUID.randomUUID()
                        .toString()
                        .substring(0, 12)
                        .toUpperCase();

        return sr.saveAndFlush(s);
    }

    // =====================================================
    // 2. CAMBIAR ESTADO
    // =====================================================

    @Transactional
    public Solicitud cambiar(
            Long id,
            long version,
            Estado destino,
            Long tecnico,
            String detalle
    ) {

        Solicitud s = sr.findById(id)
                .orElseThrow(
                        () -> new NoSuchElementException(
                                "Solicitud inexistente"
                        )
                );

        // Verificar concurrencia optimista

        if (s.version != version) {
            throw new IllegalStateException(
                    "Version obsoleta"
            );
        }

        if (destino == null) {
            throw new IllegalArgumentException(
                    "El estado de destino es obligatorio"
            );
        }

        Estado anterior = s.estado;

        // =================================================
        // VALIDAR TECNICO
        // =================================================

        Tecnico tecnicoSeleccionado = null;

        if (destino == Estado.ASIGNADA) {

            if (tecnico == null) {
                throw new IllegalArgumentException(
                        "Tecnico obligatorio"
                );
            }

            tecnicoSeleccionado = tr.findById(tecnico)
                    .orElseThrow(
                            () -> new NoSuchElementException(
                                    "Tecnico inexistente"
                            )
                    );

            if (!tecnicoSeleccionado.activo) {
                throw new IllegalStateException(
                        "El tecnico se encuentra inactivo"
                );
            }

            if (!tecnicoSeleccionado.compatible(s.tipo)) {
                throw new IllegalStateException(
                        "Tecnico incompatible con la solicitud"
                );
            }

            s.tecnico = tecnicoSeleccionado;
        }

        // =================================================
        // PATRON STATE
        // =================================================

        Estados.para(anterior).validar(
                destino,
                detalle,
                s
        );

        // Aplicar transición válida

        s.estado = destino;

        if (destino == Estado.RESUELTA) {
            s.diagnostico = detalle;
        }

        // =================================================
        // PERSISTENCIA Y CONTROL DE VERSION
        // =================================================

        Solicitud actualizada = sr.saveAndFlush(s);

        // Hibernate actualiza @Version durante el flush.

        long versionActualizada = actualizada.version;

        if (versionActualizada <= version) {
            throw new IllegalStateException(
                    "No se actualizo la version de la solicitud"
            );
        }

        // =================================================
        // HISTORIAL TRANSACCIONAL
        // =================================================

        HistorialEstado historial = new HistorialEstado();

        historial.solicitud = actualizada;
        historial.anterior = anterior;
        historial.nuevo = destino;
        historial.detalle = detalle;
        historial.fechaCambio = LocalDateTime.now();

        hr.saveAndFlush(historial);

        // =================================================
        // PATRON OBSERVER
        // =================================================

        EventoEstado evento = new EventoEstado(
                actualizada.id,
                anterior,
                destino,
                historial.fechaCambio
        );

        String correoCliente = actualizada.cliente.correo;

        // Notificar solamente después de confirmar
        // satisfactoriamente la transacción.

        if (TransactionSynchronizationManager
                .isSynchronizationActive()) {

            TransactionSynchronizationManager
                    .registerSynchronization(
                            new TransactionSynchronization() {

                                @Override
                                public void afterCommit() {

                                    notificarObservadores(
                                            evento,
                                            correoCliente
                                    );
                                }
                            }
                    );

        } else {

            // Respaldo para invocaciones sin
            // sincronización transaccional activa.

            notificarObservadores(
                    evento,
                    correoCliente
            );
        }

        return actualizada;
    }

    // =====================================================
    // 3. NOTIFICAR OBSERVADORES
    // =====================================================

    private void notificarObservadores(
            EventoEstado evento,
            String correo
    ) {

        for (Observador observador : observers) {

            try {

                observador.actualizar(
                        evento,
                        correo
                );

            } catch (Exception ex) {

                System.err.println(
                        "Error al ejecutar observador: "
                                + ex.getMessage()
                );
            }
        }
    }

    // =====================================================
    // 4. LISTAR SOLICITUDES CON FILTROS
    // =====================================================

    @Transactional(readOnly = true)
    public Page<Solicitud> listar(
            Estado estado,
            Prioridad prioridad,
            Long tecnico,
            Long cliente,
            LocalDate desde,
            LocalDate hasta,
            int page,
            int size
    ) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "La pagina no puede ser negativa"
            );
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "El tamaño debe estar entre 1 y 100"
            );
        }

        List<Solicitud> todas = sr.findAll();

        List<Solicitud> filtradas = todas.stream()

                .filter(s ->
                        estado == null
                                || s.estado == estado
                )

                .filter(s ->
                        prioridad == null
                                || s.prioridad == prioridad
                )

                .filter(s ->
                        tecnico == null
                                || (
                                    s.tecnico != null
                                    && s.tecnico.id.equals(tecnico)
                                )
                )

                .filter(s ->
                        cliente == null
                                || s.cliente.id.equals(cliente)
                )

                .filter(s ->
                        desde == null
                                || !s.fechaRegistro
                                        .toLocalDate()
                                        .isBefore(desde)
                )

                .filter(s ->
                        hasta == null
                                || !s.fechaRegistro
                                        .toLocalDate()
                                        .isAfter(hasta)
                )

                .sorted(
                        Comparator.comparing(
                                (Solicitud s) -> s.fechaRegistro
                        ).reversed()
                )

                .toList();

        int inicio = (int) Math.min(
                (long) page * size,
                filtradas.size()
        );

        int fin = Math.min(
                inicio + size,
                filtradas.size()
        );

        return new PageImpl<>(
                filtradas.subList(inicio, fin),
                PageRequest.of(page, size),
                filtradas.size()
        );
    }

    // =====================================================
    // 5. DASHBOARD EMPRESARIAL
    // =====================================================

    @Transactional(readOnly = true)
    public Map<String, Object> dashboard() {

        List<Solicitud> solicitudes = sr.findAll();

        Map<String, Object> indicadores =
                new LinkedHashMap<>();

        // Total de solicitudes

        indicadores.put(
                "total",
                solicitudes.size()
        );

        // Distribución por estados

        Map<String, Long> estados =
                new LinkedHashMap<>();

        for (Estado estado : Estado.values()) {

            long cantidad = solicitudes.stream()
                    .filter(s -> s.estado == estado)
                    .count();

            estados.put(
                    estado.name(),
                    cantidad
            );
        }

        indicadores.put(
                "estados",
                estados
        );

        // Solicitudes urgentes y críticas abiertas

        long urgentes = solicitudes.stream()

                .filter(s ->
                        s.estado != Estado.RESUELTA
                                && s.estado != Estado.CANCELADA
                )

                .filter(s ->
                        s.prioridad != Prioridad.NORMAL
                )

                .count();

        indicadores.put(
                "urgentesCriticasAbiertas",
                urgentes
        );

        // Ingresos correspondientes a solicitudes resueltas

        BigDecimal ingresos = solicitudes.stream()

                .filter(s ->
                        s.estado == Estado.RESUELTA
                )

                .map(s -> s.costoTotal)

                .filter(Objects::nonNull)

                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );

        indicadores.put(
                "ingresosResueltas",
                ingresos
        );

        // Carga laboral por técnico

        Map<String, Long> cargaTecnicos =
                new LinkedHashMap<>();

        EnumSet<Estado> estadosActivos = EnumSet.of(
                Estado.ASIGNADA,
                Estado.EN_ATENCION,
                Estado.EN_ESPERA
        );

        for (Tecnico tecnico : tr.findAll()) {

            long carga = solicitudes.stream()

                    .filter(s ->
                            s.tecnico != null
                                    && s.tecnico.id.equals(tecnico.id)
                    )

                    .filter(s ->
                            estadosActivos.contains(s.estado)
                    )

                    .count();

            // Utilizar ID para distinguir técnicos
            // que comparten el mismo nombre.

            String identificador = tecnico.id
                    + " - "
                    + tecnico.nombre;

            cargaTecnicos.put(
                    identificador,
                    carga
            );
        }

        indicadores.put(
                "cargaTecnicos",
                cargaTecnicos
        );

        return indicadores;
    }

    // =====================================================
    // 6. OBTENER SOLICITUD
    // =====================================================

    @Transactional(readOnly = true)
    public Solicitud obtener(Long id) {

        return sr.findById(id)
                .orElseThrow(
                        () -> new NoSuchElementException(
                                "Solicitud inexistente"
                        )
                );
    }

    // =====================================================
    // 7. CONSULTAR HISTORIAL
    // =====================================================

    @Transactional(readOnly = true)
    public List<HistorialEstado> historial(Long id) {

        obtener(id);

        return hr.findBySolicitudIdOrderByFechaCambioAsc(
                id
        );
    }
}