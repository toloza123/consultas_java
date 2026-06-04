package controlador;

import modelo.Medico;
import modelo.Usuario;
import servicio.IUsuarioServicio;
import servicio.MedicoServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminControlador {

    @Autowired private IUsuarioServicio usuarioServicio;
    @Autowired private MedicoServicio medicoServicio;

    // ── USUARIOS ──────────────────────────────────────────────

    @GetMapping("/usuarios")
    public String listarUsuarios(Authentication auth, Model model) {
        model.addAttribute("usuarios", usuarioServicio.listarUsuarios());
        model.addAttribute("usuarioActual",
                usuarioServicio.buscarPorCorreo(auth.getName()).orElse(null));
        return "admin/usuarios";
    }

    /**
     * Registrar nuevo usuario desde el panel admin.
     * Si el rol es ROLE_MEDICO, también crea el registro en la tabla medicos
     * con los datos adicionales (especialidad, teléfono, horario).
     */
    @PostMapping("/usuarios/nuevo")
    public String crearUsuario(
            @RequestParam String nombre,
            @RequestParam String correo,
            @RequestParam String contrasena,
            @RequestParam String rol,
            // Campos adicionales para médico
            @RequestParam(value = "especialidad", required = false) String especialidad,
            @RequestParam(value = "telefono",     required = false) String telefono,
            @RequestParam(value = "horarioInicio",required = false) String horarioInicio,
            @RequestParam(value = "horarioFin",   required = false) String horarioFin,
            RedirectAttributes attr) {

        if (usuarioServicio.existeCorreo(correo)) {
            attr.addFlashAttribute("mensajeError", "El correo " + correo + " ya está registrado.");
            return "redirect:/admin/usuarios";
        }

        // Crear el usuario con el rol indicado
        usuarioServicio.registrarConRol(nombre, correo, contrasena, rol);

        // Si es médico, crear también su registro en la tabla medicos
        if ("ROLE_MEDICO".equals(rol)) {
            // Verificar que no exista ya un médico con ese correo
            boolean medicoExiste = medicoServicio.listarTodos().stream()
                    .anyMatch(m -> correo.equals(m.getCorreo()));
            if (!medicoExiste) {
                Medico medico = new Medico();
                medico.setNombre(nombre);
                medico.setCorreo(correo);
                medico.setEspecialidad(especialidad != null && !especialidad.isBlank()
                        ? especialidad : "General");
                medico.setTelefono(telefono);
                medico.setHorarioInicio(horarioInicio != null && !horarioInicio.isBlank()
                        ? horarioInicio : "08:00");
                medico.setHorarioFin(horarioFin != null && !horarioFin.isBlank()
                        ? horarioFin : "17:00");
                medico.setActivo(true);
                medicoServicio.guardar(medico);
            }
            attr.addFlashAttribute("mensajeExito",
                "Médico registrado. Puede iniciar sesión con: " + correo);
        } else {
            attr.addFlashAttribute("mensajeExito", "Usuario registrado correctamente.");
        }

        return "redirect:/admin/usuarios";
    }

    @PostMapping("/usuarios/toggle/{id}")
    public String toggleActivo(@PathVariable Long id, RedirectAttributes attr) {
        usuarioServicio.buscarPorId(id).ifPresent(u ->
                usuarioServicio.actualizarActivo(id, !u.isActivo()));
        attr.addFlashAttribute("mensajeExito", "Estado del usuario actualizado.");
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/usuarios/eliminar/{id}")
    public String eliminarUsuario(@PathVariable Long id, Authentication auth,
                                  RedirectAttributes attr) {
        usuarioServicio.buscarPorCorreo(auth.getName()).ifPresent(actual -> {
            if (!actual.getId().equals(id)) {
                usuarioServicio.eliminar(id);
                attr.addFlashAttribute("mensajeExito", "Usuario eliminado.");
            } else {
                attr.addFlashAttribute("mensajeError", "No puedes eliminar tu propia cuenta.");
            }
        });
        return "redirect:/admin/usuarios";
    }

    // ── MÉDICOS ───────────────────────────────────────────────

    @GetMapping("/medicos")
    public String listarMedicos(Model model) {
        model.addAttribute("medicos", medicoServicio.listarTodos());
        model.addAttribute("medico", new Medico());
        return "admin/medicos";
    }

    @PostMapping("/medicos/nuevo")
    public String crearMedico(
            @ModelAttribute("medico") Medico medico,
            @RequestParam(value = "contrasena", required = false) String contrasena,
            RedirectAttributes attr) {

        if (medico.getCorreo() != null && !medico.getCorreo().isBlank()) {
            if (usuarioServicio.existeCorreo(medico.getCorreo())) {
                attr.addFlashAttribute("mensajeError",
                    "El correo " + medico.getCorreo() + " ya está registrado como usuario.");
                return "redirect:/admin/medicos";
            }
            String pass = (contrasena != null && !contrasena.isBlank()) ? contrasena : "medico123";
            usuarioServicio.registrarConRol(medico.getNombre(), medico.getCorreo(), pass, "ROLE_MEDICO");
        }

        medico.setActivo(true);
        medicoServicio.guardar(medico);
        attr.addFlashAttribute("mensajeExito",
            "Médico registrado correctamente." +
            (medico.getCorreo() != null && !medico.getCorreo().isBlank()
                ? " Usuario creado: puede iniciar sesión con su correo."
                : ""));
        return "redirect:/admin/medicos";
    }

    @PostMapping("/medicos/editar/{id}")
    public String actualizarMedico(@PathVariable Long id,
                                   @ModelAttribute("medico") Medico medico,
                                   RedirectAttributes attr) {
        medicoServicio.buscarPorId(id).ifPresent(m -> {
            m.setNombre(medico.getNombre());
            m.setEspecialidad(medico.getEspecialidad());
            m.setTelefono(medico.getTelefono());
            m.setCorreo(medico.getCorreo());
            m.setHorarioInicio(medico.getHorarioInicio());
            m.setHorarioFin(medico.getHorarioFin());
            medicoServicio.guardar(m);
        });
        attr.addFlashAttribute("mensajeExito", "Médico actualizado correctamente.");
        return "redirect:/admin/medicos";
    }

    @PostMapping("/medicos/toggle/{id}")
    public String toggleMedico(@PathVariable Long id, RedirectAttributes attr) {
        medicoServicio.toggleActivo(id);
        attr.addFlashAttribute("mensajeExito", "Estado del médico actualizado.");
        return "redirect:/admin/medicos";
    }

    @PostMapping("/medicos/eliminar/{id}")
    public String eliminarMedico(@PathVariable Long id, RedirectAttributes attr) {
        medicoServicio.eliminar(id);
        attr.addFlashAttribute("mensajeExito", "Médico eliminado.");
        return "redirect:/admin/medicos";
    }
}
