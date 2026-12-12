package pe.edu.upsjb.solicitudes.web;

import pe.edu.upsjb.solicitudes.service.*;
import pe.edu.upsjb.solicitudes.domain.*;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;

@Controller
public class WebController {

    private final SolicitudService solicitudService;
    private final ClienteService clienteService;
    private final TecnicoService tecnicoService;

    public WebController(
            SolicitudService solicitudService,
            ClienteService clienteService,
            TecnicoService tecnicoService
    ) {
        this.solicitudService = solicitudService;
        this.clienteService = clienteService;
        this.tecnicoService = tecnicoService;
    }

    // =====================================================
    // 1. DASHBOARD Y PÁGINA PRINCIPAL
    // =====================================================

    @GetMapping("/")
    public String home(
            @RequestParam(required = false) Estado estado,
            @RequestParam(required = false) Prioridad prioridad,
            @RequestParam(required = false) Long tecnico,
            @RequestParam(required = false) Long cliente,
            @RequestParam(required = false)
            @org.springframework.format.annotation.DateTimeFormat(
                    iso = org.springframework.format.annotation
                            .DateTimeFormat.ISO.DATE
            )
            LocalDate desde,
            @RequestParam(required = false)
            @org.springframework.format.annotation.DateTimeFormat(
                    iso = org.springframework.format.annotation
                            .DateTimeFormat.ISO.DATE
            )
            LocalDate hasta,
            @RequestParam(defaultValue = "0") int page,
            Model model
    ) {

        Page<Solicitud> solicitudes = solicitudService.listar(
                estado,
                prioridad,
                tecnico,
                cliente,
                desde,
                hasta,
                Math.max(0, page),
                10
        );

        model.addAttribute(
                "dashboard",
                solicitudService.dashboard()
        );

        model.addAttribute(
                "solicitudes",
                solicitudes
        );

        model.addAttribute(
                "clientes",
                clienteService.listar()
        );

        model.addAttribute(
                "tecnicos",
                tecnicoService.listar()
        );

        model.addAttribute(
                "tipos",
                Tipo.values()
        );

        model.addAttribute(
                "prioridades",
                Prioridad.values()
        );

        model.addAttribute(
                "estados",
                Estado.values()
        );

        model.addAttribute(
                "especialidades",
                Tecnico.Especialidad.values()
        );

        // Filtros seleccionados

        model.addAttribute("filtroEstado", estado);
        model.addAttribute("filtroPrioridad", prioridad);
        model.addAttribute("filtroTecnico", tecnico);
        model.addAttribute("filtroCliente", cliente);
        model.addAttribute("filtroDesde", desde);
        model.addAttribute("filtroHasta", hasta);

        // Paginación

        model.addAttribute(
                "paginaActual",
                solicitudes.getNumber()
        );

        model.addAttribute(
                "totalPaginas",
                solicitudes.getTotalPages()
        );

        model.addAttribute(
                "totalRegistros",
                solicitudes.getTotalElements()
        );

        return "inicio";
    }

    // =====================================================
    // 2. REGISTRAR SOLICITUD
    // =====================================================

    @PostMapping("/web/solicitudes")
    public String crearSolicitud(
            @RequestParam Long clienteId,
            @RequestParam Tipo tipo,
            @RequestParam int equipos,
            @RequestParam Prioridad prioridad,
            RedirectAttributes redirect
    ) {

        try {

            Solicitud solicitud = solicitudService.crear(
                    clienteId,
                    tipo,
                    equipos,
                    prioridad
            );

            redirect.addFlashAttribute(
                    "mensaje",
                    "Solicitud registrada: " + solicitud.codigo
            );

        } catch (Exception e) {

            redirect.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/";
    }

    // =====================================================
    // 3. CAMBIAR ESTADO DE SOLICITUD
    // =====================================================

    @PostMapping("/web/estado")
    public String cambiarEstado(
            @RequestParam Long id,
            @RequestParam long version,
            @RequestParam Estado destino,
            @RequestParam(required = false) Long tecnicoId,
            @RequestParam(defaultValue = "") String detalle,
            RedirectAttributes redirect
    ) {

        try {

            Solicitud solicitud = solicitudService.cambiar(
                    id,
                    version,
                    destino,
                    tecnicoId,
                    detalle
            );

            redirect.addFlashAttribute(
                    "mensaje",
                    "Solicitud " + solicitud.codigo
                            + " actualizada a " + solicitud.estado
            );

        } catch (Exception e) {

            redirect.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/";
    }

    // =====================================================
    // 4. CONSULTAR HISTORIAL DE SOLICITUD
    // =====================================================

    @GetMapping("/web/solicitudes/{id}/historial")
    public String historialSolicitud(
            @PathVariable Long id,
            Model model
    ) {

        Solicitud solicitud = solicitudService.obtener(id);

        List<HistorialEstado> historial =
                solicitudService.historial(id);

        model.addAttribute(
                "solicitud",
                solicitud
        );

        model.addAttribute(
                "historial",
                historial
        );

        return "historial";
    }

    // =====================================================
    // 5. REGISTRAR CLIENTE
    // =====================================================

    @PostMapping("/web/clientes")
    public String registrarCliente(
            @ModelAttribute Cliente cliente,
            RedirectAttributes redirect
    ) {

        try {

            clienteService.crear(cliente);

            redirect.addFlashAttribute(
                    "mensaje",
                    "Cliente registrado correctamente"
            );

        } catch (Exception e) {

            redirect.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/";
    }

    // =====================================================
    // 6. ACTUALIZAR CLIENTE
    // =====================================================

    @PostMapping("/web/clientes/{id}/editar")
    public String actualizarCliente(
            @PathVariable Long id,
            @ModelAttribute Cliente cliente,
            RedirectAttributes redirect
    ) {

        try {

            clienteService.actualizar(
                    id,
                    cliente
            );

            redirect.addFlashAttribute(
                    "mensaje",
                    "Cliente actualizado correctamente"
            );

        } catch (Exception e) {

            redirect.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/";
    }

    // =====================================================
    // 7. ELIMINAR CLIENTE
    // =====================================================

    @PostMapping("/web/clientes/{id}/eliminar")
    public String eliminarCliente(
            @PathVariable Long id,
            RedirectAttributes redirect
    ) {

        try {

            clienteService.eliminar(id);

            redirect.addFlashAttribute(
                    "mensaje",
                    "Cliente eliminado correctamente"
            );

        } catch (Exception e) {

            redirect.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/";
    }

    // =====================================================
    // 8. REGISTRAR TÉCNICO
    // =====================================================

    @PostMapping("/web/tecnicos")
    public String registrarTecnico(
            @ModelAttribute Tecnico tecnico,
            RedirectAttributes redirect
    ) {

        try {

            tecnicoService.guardar(tecnico);

            redirect.addFlashAttribute(
                    "mensaje",
                    "Técnico registrado correctamente"
            );

        } catch (Exception e) {

            redirect.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/";
    }

    // =====================================================
    // 9. ACTUALIZAR TÉCNICO
    // =====================================================

    @PostMapping("/web/tecnicos/{id}/editar")
    public String actualizarTecnico(
            @PathVariable Long id,
            @ModelAttribute Tecnico tecnico,
            RedirectAttributes redirect
    ) {

        try {

            tecnicoService.actualizar(
                    id,
                    tecnico
            );

            redirect.addFlashAttribute(
                    "mensaje",
                    "Técnico actualizado correctamente"
            );

        } catch (Exception e) {

            redirect.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/";
    }

    // =====================================================
    // 10. ELIMINAR TÉCNICO
    // =====================================================

    @PostMapping("/web/tecnicos/{id}/eliminar")
    public String eliminarTecnico(
            @PathVariable Long id,
            RedirectAttributes redirect
    ) {

        try {

            tecnicoService.eliminar(id);

            redirect.addFlashAttribute(
                    "mensaje",
                    "Técnico eliminado correctamente"
            );

        } catch (Exception e) {

            redirect.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/";
    }
}