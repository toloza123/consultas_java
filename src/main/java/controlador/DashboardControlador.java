package controlador;

import modelo.Medico;
import modelo.Usuario;
import servicio.CitaServicio;
import servicio.IUsuarioServicio;
import servicio.LecturaBiometricaServicio;
import servicio.MedicoServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Controller
public class DashboardControlador {

    @Autowired private IUsuarioServicio usuarioServicio;
    @Autowired private CitaServicio citaServicio;
    @Autowired private LecturaBiometricaServicio lecturaServicio;
    @Autowired private MedicoServicio medicoServicio;

    private static final DateTimeFormatter FMT_FECHA     = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FMT_FECHAHORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        model.addAttribute("fechaHoy", LocalDate.now().format(FMT_FECHA));

        if (auth != null) {
            Optional<Usuario> usuarioOpt = usuarioServicio.buscarPorCorreo(auth.getName());
            usuarioOpt.ifPresent(u -> {
                model.addAttribute("usuarioActual", u);
                if (u.getFechaRegistro() != null) {
                    model.addAttribute("fechaRegistro", u.getFechaRegistro().format(FMT_FECHAHORA));
                }

                String rol = u.getRol();

                if (rol.equals("ROLE_PACIENTE")) {
                    // Paciente: sus citas y lecturas
                    model.addAttribute("totalCitas", citaServicio.contarPorUsuario(u));
                    model.addAttribute("totalLecturas", lecturaServicio.contarPorUsuario(u));

                } else if (rol.equals("ROLE_MEDICO")) {
                    // Médico: sus citas (del médico vinculado)
                    Optional<Medico> medicoOpt = medicoServicio.listarTodos().stream()
                            .filter(m -> m.getCorreo() != null && m.getCorreo().equals(u.getCorreo()))
                            .findFirst();
                    medicoOpt.ifPresent(medico -> {
                        long citasMedico = citaServicio.listarPorMedico(medico).size();
                        long citasPendientes = citaServicio.listarPorMedico(medico).stream()
                                .filter(c -> !c.isTomada()).count();
                        long citasTomadas = citaServicio.listarPorMedico(medico).stream()
                                .filter(c -> c.isTomada()).count();
                        model.addAttribute("totalCitasMedico", citasMedico);
                        model.addAttribute("citasPendientes", citasPendientes);
                        model.addAttribute("citasTomadas", citasTomadas);
                        model.addAttribute("medicoActual", medico);
                    });
                    model.addAttribute("totalPacientes", usuarioServicio.listarPacientes().size());

                } else if (rol.equals("ROLE_ADMIN")) {
                    // Admin: estadísticas globales
                    model.addAttribute("totalUsuarios", usuarioServicio.contarUsuarios());
                    model.addAttribute("todasCitas", citaServicio.contarTodas());
                    model.addAttribute("totalMedicos", medicoServicio.listarActivos().size());
                    model.addAttribute("totalPacientes", usuarioServicio.listarPacientes().size());
                }
            });
        }
        return "dashboard";
    }
}
