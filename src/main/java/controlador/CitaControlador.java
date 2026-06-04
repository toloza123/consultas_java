package controlador;

import modelo.Cita;
import modelo.Medico;
import modelo.Usuario;
import servicio.CitaServicio;
import servicio.IUsuarioServicio;
import servicio.MedicoServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/citas")
public class CitaControlador {

    @Autowired private CitaServicio citaServicio;
    @Autowired private IUsuarioServicio usuarioServicio;
    @Autowired private MedicoServicio medicoServicio;

    private Usuario getUsuarioActual(Authentication auth) {
        return usuarioServicio.buscarPorCorreo(auth.getName()).orElse(null);
    }

    private boolean esMedicoOAdmin(Usuario u) {
        return u != null && (u.getRol().equals("ROLE_MEDICO") || u.getRol().equals("ROLE_ADMIN"));
    }

    private Optional<Medico> getMedicoDelUsuario(Usuario u) {
        if (u == null || !u.getRol().equals("ROLE_MEDICO")) return Optional.empty();
        return medicoServicio.listarTodos().stream()
                .filter(m -> m.getCorreo() != null && m.getCorreo().equals(u.getCorreo()))
                .findFirst();
    }

    /** Lista de citas:
     *  - MEDICO: solo las suyas (filtrado por medico vinculado)
     *  - ADMIN: todas
     *  - PACIENTE: solo las propias */
    @GetMapping
    public String listar(Authentication auth, Model model) {
        Usuario u = getUsuarioActual(auth);
        List<Cita> citas;

        if (u != null && u.getRol().equals("ROLE_ADMIN")) {
            citas = citaServicio.listarTodas();
        } else if (u != null && u.getRol().equals("ROLE_MEDICO")) {
            Optional<Medico> medicoOpt = getMedicoDelUsuario(u);
            citas = medicoOpt.map(citaServicio::listarPorMedico).orElse(List.of());
        } else {
            citas = citaServicio.listarPorUsuario(u);
        }

        model.addAttribute("citas", citas);
        model.addAttribute("usuarioActual", u);
        return "citas/lista";
    }

    /** Solo PACIENTE puede acceder al formulario de nueva cita */
    @GetMapping("/nueva")
    public String nuevaForm(Authentication auth, Model model) {
        Usuario u = getUsuarioActual(auth);
        if (esMedicoOAdmin(u)) return "redirect:/citas";
        model.addAttribute("especialidades", medicoServicio.listarEspecialidades());
        model.addAttribute("medicos", List.of());
        model.addAttribute("usuarioActual", u);
        return "citas/form";
    }

    /** AJAX: médicos por especialidad */
    @GetMapping("/medicos-por-especialidad")
    @ResponseBody
    public List<Medico> medicosPorEspecialidad(@RequestParam String especialidad) {
        return medicoServicio.listarPorEspecialidad(especialidad);
    }

    /** AJAX: horas disponibles para un médico en una fecha */
    @GetMapping("/horas-disponibles")
    @ResponseBody
    public List<String> horasDisponibles(
            @RequestParam Long medicoId,
            @RequestParam String fecha) {

        Medico medico = medicoServicio.buscarPorId(medicoId).orElse(null);
        if (medico == null || medico.getHorarioInicio() == null) return List.of();

        LocalDate dia = LocalDate.parse(fecha);
        LocalTime inicio = LocalTime.parse(medico.getHorarioInicio());
        LocalTime fin    = LocalTime.parse(medico.getHorarioFin());

        List<LocalDateTime> ocupadas = citaServicio.horasOcupadas(medicoId, dia);

        List<String> disponibles = new ArrayList<>();
        LocalTime hora = inicio;
        while (hora.isBefore(fin)) {
            LocalDateTime slot = LocalDateTime.of(dia, hora);
            if (!ocupadas.contains(slot)) {
                disponibles.add(hora.toString());
            }
            hora = hora.plusHours(1);
        }
        return disponibles;
    }

    /** Crear nueva cita - solo PACIENTE */
    @PostMapping("/nueva")
    public String crear(
            @RequestParam(value = "medicoId", required = false) Long medicoId,
            @RequestParam(value = "especialidad", required = false) String especialidad,
            @RequestParam(value = "fechaDate", required = false) String fechaDate,
            @RequestParam(value = "fechaHora", required = false) String fechaHora,
            Authentication auth, Model model, RedirectAttributes attr) {

        Usuario u = getUsuarioActual(auth);
        if (esMedicoOAdmin(u)) return "redirect:/citas";

        if (medicoId == null || fechaDate == null || fechaHora == null
                || fechaDate.isEmpty() || fechaHora.isEmpty()) {
            model.addAttribute("especialidades", medicoServicio.listarEspecialidades());
            model.addAttribute("medicos", especialidad != null
                    ? medicoServicio.listarPorEspecialidad(especialidad) : List.of());
            model.addAttribute("especialidadSeleccionada", especialidad);
            model.addAttribute("usuarioActual", u);
            model.addAttribute("error", "Complete todos los campos.");
            return "citas/form";
        }

        LocalDateTime fechaHoraFinal = LocalDateTime.of(
                LocalDate.parse(fechaDate), LocalTime.parse(fechaHora));

        if (fechaHoraFinal.isBefore(LocalDateTime.now())) {
            model.addAttribute("especialidades", medicoServicio.listarEspecialidades());
            model.addAttribute("medicos", medicoServicio.listarPorEspecialidad(especialidad));
            model.addAttribute("especialidadSeleccionada", especialidad);
            model.addAttribute("usuarioActual", u);
            model.addAttribute("error", "La fecha debe ser futura.");
            return "citas/form";
        }

        Cita cita = new Cita();
        cita.setUsuario(u);
        cita.setFecha(fechaHoraFinal);
        medicoServicio.buscarPorId(medicoId).ifPresent(cita::setMedico);
        citaServicio.guardar(cita);
        attr.addFlashAttribute("mensajeExito", "¡Cita agendada exitosamente!");
        return "redirect:/citas";
    }

    /** Editar cita - solo PACIENTE */
    @GetMapping("/editar/{id}")
    public String editarForm(@PathVariable Long id, Authentication auth, Model model) {
        Usuario u = getUsuarioActual(auth);
        if (esMedicoOAdmin(u)) return "redirect:/citas";
        return citaServicio.buscarPorId(id).map(cita -> {
            String esp = cita.getMedico() != null ? cita.getMedico().getEspecialidad() : null;
            model.addAttribute("cita", cita);
            model.addAttribute("especialidades", medicoServicio.listarEspecialidades());
            model.addAttribute("medicos", esp != null
                    ? medicoServicio.listarPorEspecialidad(esp) : List.of());
            model.addAttribute("especialidadSeleccionada", esp);
            model.addAttribute("usuarioActual", u);
            return "citas/form";
        }).orElse("redirect:/citas");
    }

    @PostMapping("/editar/{id}")
    public String actualizar(@PathVariable Long id,
            @RequestParam(value = "medicoId", required = false) Long medicoId,
            @RequestParam(value = "especialidad", required = false) String especialidad,
            @RequestParam(value = "fechaDate", required = false) String fechaDate,
            @RequestParam(value = "fechaHora", required = false) String fechaHora,
            Authentication auth, RedirectAttributes attr) {

        Usuario u = getUsuarioActual(auth);
        if (esMedicoOAdmin(u)) return "redirect:/citas";

        if (medicoId == null || fechaDate == null || fechaHora == null) {
            attr.addFlashAttribute("mensajeError", "Complete todos los campos.");
            return "redirect:/citas/editar/" + id;
        }

        LocalDateTime fechaHoraFinal = LocalDateTime.of(
                LocalDate.parse(fechaDate), LocalTime.parse(fechaHora));

        citaServicio.buscarPorId(id).ifPresent(c -> {
            c.setFecha(fechaHoraFinal);
            medicoServicio.buscarPorId(medicoId).ifPresent(c::setMedico);
            citaServicio.guardar(c);
        });
        attr.addFlashAttribute("mensajeExito", "Cita actualizada correctamente.");
        return "redirect:/citas";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, Authentication auth, RedirectAttributes attr) {
        Usuario u = getUsuarioActual(auth);
        if (esMedicoOAdmin(u)) return "redirect:/citas";
        citaServicio.eliminar(id);
        attr.addFlashAttribute("mensajeExito", "Cita eliminada.");
        return "redirect:/citas";
    }

    /** MÉDICO: terminar una cita (marcarla como tomada) */
    @PostMapping("/terminar/{id}")
    public String terminarCita(@PathVariable Long id, Authentication auth, RedirectAttributes attr) {
        Usuario u = getUsuarioActual(auth);
        if (u == null || !u.getRol().equals("ROLE_MEDICO")) return "redirect:/citas";
        citaServicio.terminarCita(id);
        attr.addFlashAttribute("mensajeExito", "Cita marcada como tomada.");
        return "redirect:/citas";
    }
}
