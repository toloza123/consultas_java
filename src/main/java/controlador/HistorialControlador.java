package controlador;

import modelo.LecturaBiometrica;
import modelo.Medico;
import modelo.Usuario;
import servicio.IUsuarioServicio;
import servicio.LecturaBiometricaServicio;
import servicio.MedicoServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/historial")
public class HistorialControlador {

    @Autowired private LecturaBiometricaServicio lecturaServicio;
    @Autowired private IUsuarioServicio usuarioServicio;
    @Autowired private MedicoServicio medicoServicio;

    private Usuario getUsuarioActual(Authentication auth) {
        return usuarioServicio.buscarPorCorreo(auth.getName()).orElse(null);
    }

    /** Lista de sesiones (consultas) agrupadas por fecha */
    @GetMapping
    public String verHistorial(Authentication auth, Model model,
                               @RequestParam(value = "pacienteId", required = false) Long pacienteId) {
        Usuario usuarioActual = getUsuarioActual(auth);
        Usuario paciente;

        boolean esMedicoOAdmin = usuarioActual != null &&
                (usuarioActual.getRol().equals("ROLE_MEDICO") ||
                 usuarioActual.getRol().equals("ROLE_ADMIN"));

        if (esMedicoOAdmin && pacienteId != null) {
            paciente = usuarioServicio.buscarPorId(pacienteId).orElse(usuarioActual);
        } else {
            paciente = usuarioActual;
        }

        // Mapa idSesion → lectura representativa (ordenado del más reciente)
        Map<Long, LecturaBiometrica> sesiones = lecturaServicio.sesionesConRepresentativa(paciente);

        model.addAttribute("sesiones", sesiones);
        model.addAttribute("usuarioActual", usuarioActual);
        model.addAttribute("paciente", paciente);
        model.addAttribute("esMedicoOAdmin", esMedicoOAdmin);

        if (esMedicoOAdmin) {
            model.addAttribute("pacientes", usuarioServicio.listarPacientes());
        }
        return "historial/lista";
    }

    /** Ver lecturas detalladas de una sesión */
    @GetMapping("/sesion/{idSesion}")
    public String verSesion(@PathVariable Long idSesion,
                            @RequestParam(value = "pacienteId", required = false) Long pacienteId,
                            Authentication auth, Model model) {
        Usuario usuarioActual = getUsuarioActual(auth);
        boolean esMedicoOAdmin = usuarioActual != null &&
                (usuarioActual.getRol().equals("ROLE_MEDICO") ||
                 usuarioActual.getRol().equals("ROLE_ADMIN"));

        List<LecturaBiometrica> lecturas = lecturaServicio.listarPorSesion(idSesion);

        // Tomar la primera para obtener paciente y médico
        LecturaBiometrica primera = lecturas.isEmpty() ? null : lecturas.get(0);
        Usuario paciente = primera != null ? primera.getUsuario() :
                (pacienteId != null ? usuarioServicio.buscarPorId(pacienteId).orElse(usuarioActual) : usuarioActual);

        model.addAttribute("lecturas", lecturas);
        model.addAttribute("idSesion", idSesion);
        model.addAttribute("paciente", paciente);
        model.addAttribute("esMedicoOAdmin", esMedicoOAdmin);
        model.addAttribute("pacienteId", pacienteId);
        return "historial/detalle";
    }

    /** Guardar múltiples lecturas biométricas con descripción por campo */
    @PostMapping("/nueva-completa")
    public String agregarCompleta(
            @RequestParam("pacienteId") Long pacienteId,
            @RequestParam(value = "presionArterial",       required = false) String presionArterial,
            @RequestParam(value = "notaPresionArterial",   required = false) String notaPresionArterial,
            @RequestParam(value = "frecuenciaCardiaca",    required = false) String frecuenciaCardiaca,
            @RequestParam(value = "notaFrecuenciaCardiaca",required = false) String notaFrecuenciaCardiaca,
            @RequestParam(value = "temperatura",           required = false) String temperatura,
            @RequestParam(value = "notaTemperatura",       required = false) String notaTemperatura,
            @RequestParam(value = "glucosa",               required = false) String glucosa,
            @RequestParam(value = "notaGlucosa",           required = false) String notaGlucosa,
            @RequestParam(value = "saturacionOxigeno",     required = false) String saturacionOxigeno,
            @RequestParam(value = "notaSaturacionOxigeno", required = false) String notaSaturacionOxigeno,
            @RequestParam(value = "peso",                  required = false) String peso,
            @RequestParam(value = "notaPeso",              required = false) String notaPeso,
            @RequestParam(value = "talla",                 required = false) String talla,
            @RequestParam(value = "notaTalla",             required = false) String notaTalla,
            @RequestParam(value = "notasGenerales",        required = false) String notasGenerales,
            @RequestParam(value = "redirectUrl",             required = false) String redirectUrl,
            Authentication auth, RedirectAttributes attr) {

        Usuario usuarioActual = getUsuarioActual(auth);
        boolean esMedicoOAdmin = usuarioActual != null &&
                (usuarioActual.getRol().equals("ROLE_MEDICO") ||
                 usuarioActual.getRol().equals("ROLE_ADMIN"));

        if (!esMedicoOAdmin) {
            attr.addFlashAttribute("mensajeError", "No tiene permisos para registrar lecturas.");
            return "redirect:/historial";
        }

        Usuario paciente = usuarioServicio.buscarPorId(pacienteId).orElse(usuarioActual);
        Optional<Medico> medicoOpt = Optional.empty();
        if (usuarioActual.getRol().equals("ROLE_MEDICO")) {
            medicoOpt = medicoServicio.listarTodos().stream()
                    .filter(m -> m.getCorreo() != null && m.getCorreo().equals(usuarioActual.getCorreo()))
                    .findFirst();
        }
        Medico medico = medicoOpt.orElse(null);

        // ID de sesión único para agrupar todas las lecturas de esta consulta
        Long idSesion = lecturaServicio.nuevaIdSesion();
        LocalDateTime ahora = LocalDateTime.now();

        guardarSiPresente("Presión arterial",     presionArterial,    " mmHg", notaPresionArterial,    paciente, medico, notasGenerales, idSesion, ahora);
        guardarSiPresente("Frecuencia cardíaca",  frecuenciaCardiaca, " bpm",  notaFrecuenciaCardiaca, paciente, medico, notasGenerales, idSesion, ahora);
        guardarSiPresente("Temperatura corporal", temperatura,        " °C",   notaTemperatura,        paciente, medico, notasGenerales, idSesion, ahora);
        guardarSiPresente("Glucosa en sangre",    glucosa,            " mg/dL",notaGlucosa,            paciente, medico, notasGenerales, idSesion, ahora);
        guardarSiPresente("Saturación de oxígeno",saturacionOxigeno,  "%",     notaSaturacionOxigeno,  paciente, medico, notasGenerales, idSesion, ahora);
        guardarSiPresente("Peso",                 peso,               " kg",   notaPeso,               paciente, medico, notasGenerales, idSesion, ahora);
        guardarSiPresente("Talla",                talla,              " cm",   notaTalla,              paciente, medico, notasGenerales, idSesion, ahora);

        attr.addFlashAttribute("mensajeExito", "Biométricas registradas correctamente.");
        if (redirectUrl != null && !redirectUrl.isBlank()) {
            return "redirect:" + redirectUrl;
        }
        return "redirect:/historial?pacienteId=" + pacienteId;
    }

    private void guardarSiPresente(String tipo, String valor, String unidad, String notaCampo,
                                   Usuario paciente, Medico medico, String notasGenerales,
                                   Long idSesion, LocalDateTime ahora) {
        if (valor == null || valor.isBlank()) return;
        LecturaBiometrica lec = new LecturaBiometrica();
        lec.setTipo(tipo);
        lec.setValor(valor.trim() + unidad);
        lec.setNotas(notasGenerales);
        lec.setNotasCampo(notaCampo != null && !notaCampo.isBlank() ? notaCampo.trim() : null);
        lec.setIdSesion(idSesion);
        lec.setUsuario(paciente);
        lec.setMedico(medico);
        lec.setFechaRegistro(ahora);
        lecturaServicio.guardar(lec);
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, Authentication auth,
                           @RequestParam(value = "pacienteId", required = false) Long pacienteId,
                           RedirectAttributes attr) {
        Usuario usuarioActual = getUsuarioActual(auth);
        boolean esMedicoOAdmin = usuarioActual != null &&
                (usuarioActual.getRol().equals("ROLE_MEDICO") ||
                 usuarioActual.getRol().equals("ROLE_ADMIN"));

        if (!esMedicoOAdmin) {
            attr.addFlashAttribute("mensajeError", "No tiene permisos para eliminar lecturas.");
            return "redirect:/historial";
        }
        lecturaServicio.eliminar(id);
        attr.addFlashAttribute("mensajeExito", "Lectura eliminada.");
        return pacienteId != null ? "redirect:/historial?pacienteId=" + pacienteId : "redirect:/historial";
    }
}
