package pe.edu.upsjb.solicitudes.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.upsjb.solicitudes.domain.Cliente;
import pe.edu.upsjb.solicitudes.domain.Tecnico;
import pe.edu.upsjb.solicitudes.domain.Tipo;
import pe.edu.upsjb.solicitudes.domain.Prioridad;
import pe.edu.upsjb.solicitudes.domain.Estado;
import pe.edu.upsjb.solicitudes.domain.Solicitud;

import pe.edu.upsjb.solicitudes.repo.ClienteRepository;
import pe.edu.upsjb.solicitudes.repo.TecnicoRepository;
import pe.edu.upsjb.solicitudes.repo.SolicitudRepository;

import pe.edu.upsjb.solicitudes.service.SolicitudService;

import java.util.List;
import java.util.Comparator;

@Component
@Order(1)
public class DatosIniciales implements CommandLineRunner {

    private static final int TOTAL_CLIENTES = 12;
    private static final int TOTAL_TECNICOS = 6;
    private static final int TOTAL_SOLICITUDES = 60;

    private final ClienteRepository clienteRepository;
    private final TecnicoRepository tecnicoRepository;
    private final SolicitudRepository solicitudRepository;
    private final SolicitudService solicitudService;

    public DatosIniciales(
            ClienteRepository clienteRepository,
            TecnicoRepository tecnicoRepository,
            SolicitudRepository solicitudRepository,
            SolicitudService solicitudService
    ) {
        this.clienteRepository = clienteRepository;
        this.tecnicoRepository = tecnicoRepository;
        this.solicitudRepository = solicitudRepository;
        this.solicitudService = solicitudService;
    }

    // =====================================================
    // INICIALIZACIÓN GENERAL
    // =====================================================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(String... args) {

        System.out.println();
        System.out.println(
                "=============================================="
        );
        System.out.println(
                "INICIALIZACIÓN DE DATOS DEL EXAMEN FINAL"
        );
        System.out.println(
                "=============================================="
        );

        validarCantidadesIniciales();

        cargarClientes();

        cargarTecnicos();

        cargarSolicitudes();

        validarCantidadesFinales();

        System.out.println();
        System.out.println(
                "=============================================="
        );
        System.out.println(
                "CARGA DE DATOS COMPLETADA"
        );
        System.out.println(
                "=============================================="
        );

        System.out.println(
                "Clientes: " + clienteRepository.count()
        );

        System.out.println(
                "Técnicos: " + tecnicoRepository.count()
        );

        System.out.println(
                "Solicitudes: " + solicitudRepository.count()
        );

        System.out.println(
                "=============================================="
        );
    }

    // =====================================================
    // VALIDAR CANTIDADES INICIALES
    // =====================================================

    private void validarCantidadesIniciales() {

        long clientes = clienteRepository.count();
        long tecnicos = tecnicoRepository.count();
        long solicitudes = solicitudRepository.count();

        if (clientes > TOTAL_CLIENTES) {
            throw new IllegalStateException(
                    "Existen más de 12 clientes."
            );
        }

        if (tecnicos > TOTAL_TECNICOS) {
            throw new IllegalStateException(
                    "Existen más de 6 técnicos."
            );
        }

        if (solicitudes > TOTAL_SOLICITUDES) {
            throw new IllegalStateException(
                    "Existen más de 60 solicitudes."
            );
        }

        System.out.println(
                "Registros existentes:"
        );

        System.out.println(
                "Clientes: " + clientes
        );

        System.out.println(
                "Técnicos: " + tecnicos
        );

        System.out.println(
                "Solicitudes: " + solicitudes
        );
    }

    // =====================================================
    // CARGAR CLIENTES
    // =====================================================

    private void cargarClientes() {

        System.out.println();
        System.out.println(
                "Verificando clientes..."
        );

        int numero = 1;

        while (clienteRepository.count() < TOTAL_CLIENTES) {

            if (numero > 1000) {
                throw new IllegalStateException(
                        "No se pudo completar la carga de clientes."
                );
            }

            String documento = String.format(
                    "9000%04d",
                    numero
            );

            if (clienteRepository.existsByDocumento(documento)) {
                numero++;
                continue;
            }

            Cliente cliente = new Cliente();

            cliente.nombre =
                    "Cliente Académico " + numero;

            cliente.documento = documento;

            cliente.correo =
                    "cliente" + numero + "@ejemplo.test";

            cliente.corporativo = numero % 3 == 0;

            clienteRepository.saveAndFlush(cliente);

            System.out.println(
                    "Cliente registrado: " + cliente.nombre
            );

            numero++;
        }
    }

    // =====================================================
    // CARGAR TÉCNICOS
    // =====================================================

    private void cargarTecnicos() {

        System.out.println();
        System.out.println(
                "Verificando técnicos..."
        );

        String[] nombres = {
                "Tecnico Software A",
                "Tecnico Hardware B",
                "Tecnico Integral C",
                "Tecnico Software D",
                "Tecnico Hardware E",
                "Tecnico Integral F"
        };

        Tecnico.Especialidad[] especialidades = {
                Tecnico.Especialidad.SOFTWARE,
                Tecnico.Especialidad.HARDWARE,
                Tecnico.Especialidad.AMBAS,
                Tecnico.Especialidad.SOFTWARE,
                Tecnico.Especialidad.HARDWARE,
                Tecnico.Especialidad.AMBAS
        };

        for (int i = 0; i < nombres.length; i++) {

            if (tecnicoRepository.count() >= TOTAL_TECNICOS) {
                break;
            }

            String nombre = nombres[i];

            boolean existe = tecnicoRepository.findAll()
                    .stream()
                    .anyMatch(
                            tecnico -> nombre.equals(tecnico.nombre)
                    );

            if (existe) {
                continue;
            }

            Tecnico tecnico = new Tecnico();

            tecnico.nombre = nombre;

            tecnico.especialidad = especialidades[i];

            tecnico.activo = true;

            tecnicoRepository.saveAndFlush(tecnico);

            System.out.println(
                    "Técnico registrado: " + tecnico.nombre
            );
        }

        if (tecnicoRepository.count() != TOTAL_TECNICOS) {
            throw new IllegalStateException(
                    "No se pudo completar la cantidad de técnicos."
            );
        }
    }

    // =====================================================
    // CARGAR SOLICITUDES
    // =====================================================

    private void cargarSolicitudes() {

        System.out.println();
        System.out.println(
                "Verificando solicitudes..."
        );

        List<Cliente> clientes = clienteRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(c -> c.id))
                .toList();

        List<Tecnico> tecnicos = tecnicoRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(t -> t.id))
                .toList();

        if (clientes.isEmpty()) {
            throw new IllegalStateException(
                    "No existen clientes disponibles."
            );
        }

        if (tecnicos.isEmpty()) {
            throw new IllegalStateException(
                    "No existen técnicos disponibles."
            );
        }

        int numero = Math.toIntExact(
                solicitudRepository.count()
        );

        while (solicitudRepository.count() < TOTAL_SOLICITUDES) {

            // Selección reproducible del cliente.

            Cliente cliente = clientes.get(
                    numero % clientes.size()
            );

            // Alternancia entre SOFTWARE y HARDWARE.

            Tipo tipo = numero % 2 == 0
                    ? Tipo.SOFTWARE
                    : Tipo.HARDWARE;

            // Distribución de prioridades.

            Prioridad prioridad = Prioridad.values()[
                    numero % Prioridad.values().length
            ];

            // Cantidad válida de equipos: 1 a 10.

            int equipos = (numero % 10) + 1;

            // Registrar utilizando el servicio existente.

            Solicitud solicitud = solicitudService.crear(
                    cliente.id,
                    tipo,
                    equipos,
                    prioridad
            );

            // Escenario de transición.

            int escenario = numero % 6;

            // =============================================
            // ESCENARIO 0: REGISTRADA
            // =============================================

            if (escenario == 0) {

                System.out.println(
                        "Solicitud registrada: " + solicitud.codigo
                );
            }

            // =============================================
            // ESCENARIOS CON ASIGNACIÓN
            // =============================================

            if (escenario > 0) {

                Tecnico tecnico = buscarTecnico(
                        tecnicos,
                        tipo
                );

                solicitud = solicitudService.cambiar(
                        solicitud.id,
                        solicitud.version,
                        Estado.ASIGNADA,
                        tecnico.id,
                        "Asignación inicial del servicio"
                );
            }

            // =============================================
            // ESCENARIOS EN ATENCIÓN
            // =============================================

            if (escenario >= 2) {

                solicitud = solicitudService.cambiar(
                        solicitud.id,
                        solicitud.version,
                        Estado.EN_ATENCION,
                        null,
                        "Inicio del diagnóstico técnico"
                );
            }

            // =============================================
            // ESCENARIOS RESUELTOS
            // =============================================

            if (escenario == 3 || escenario == 4) {

                solicitud = solicitudService.cambiar(
                        solicitud.id,
                        solicitud.version,
                        Estado.RESUELTA,
                        null,
                        "Diagnóstico completado y servicio resuelto"
                );
            }

            // =============================================
            // ESCENARIO EN ESPERA
            // =============================================

            if (escenario == 5) {

                solicitud = solicitudService.cambiar(
                        solicitud.id,
                        solicitud.version,
                        Estado.EN_ESPERA,
                        null,
                        "Pendiente de disponibilidad de repuestos"
                );
            }

            System.out.println(
                    "Solicitud " + solicitud.codigo
                            + " | Estado: " + solicitud.estado
                            + " | Versión: " + solicitud.version
            );

            numero++;
        }
    }

    // =====================================================
    // SELECCIONAR TÉCNICO COMPATIBLE
    // =====================================================

    private Tecnico buscarTecnico(
            List<Tecnico> tecnicos,
            Tipo tipo
    ) {

        for (Tecnico tecnico : tecnicos) {

            if (tecnico.activo && tecnico.compatible(tipo)) {
                return tecnico;
            }
        }

        throw new IllegalStateException(
                "No existe técnico compatible para " + tipo
        );
    }

    // =====================================================
    // VALIDAR RESULTADOS FINALES
    // =====================================================

    private void validarCantidadesFinales() {

        long clientes = clienteRepository.count();
        long tecnicos = tecnicoRepository.count();
        long solicitudes = solicitudRepository.count();

        if (clientes != TOTAL_CLIENTES) {
            throw new IllegalStateException(
                    "Cantidad incorrecta de clientes: " + clientes
            );
        }

        if (tecnicos != TOTAL_TECNICOS) {
            throw new IllegalStateException(
                    "Cantidad incorrecta de técnicos: " + tecnicos
            );
        }

        if (solicitudes != TOTAL_SOLICITUDES) {
            throw new IllegalStateException(
                    "Cantidad incorrecta de solicitudes: "
                            + solicitudes
            );
        }
    }
}