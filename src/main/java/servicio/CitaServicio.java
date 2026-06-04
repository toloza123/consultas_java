package servicio;

import modelo.Cita;
import modelo.Medico;
import modelo.Usuario;
import repositorio.CitaRepositorio;
import repositorio.MedicoRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class CitaServicio {

    @Autowired private CitaRepositorio citaRepositorio;
    @Autowired private MedicoRepositorio medicoRepositorio;

    public List<Cita> listarPorUsuario(Usuario usuario) {
        return citaRepositorio.findByUsuarioOrderByFechaAsc(usuario);
    }

    public List<Cita> listarTodas() {
        return citaRepositorio.findAllByOrderByFechaAsc();
    }

    public List<Cita> listarPorMedico(Medico medico) {
        return citaRepositorio.findByMedicoOrderByFechaAsc(medico);
    }

    public List<Medico> listarMedicos() {
        return medicoRepositorio.findByActivoTrue();
    }

    public List<Medico> listarMedicosPorEspecialidad(String especialidad) {
        return medicoRepositorio.findByEspecialidadAndActivoTrue(especialidad);
    }

    public List<LocalDateTime> horasOcupadas(Long medicoId, LocalDate dia) {
        LocalDateTime inicio = dia.atStartOfDay();
        LocalDateTime fin    = dia.atTime(LocalTime.MAX);
        return citaRepositorio.findByMedicoIdAndFechaBetween(medicoId, inicio, fin)
                .stream()
                .map(Cita::getFecha)
                .collect(Collectors.toList());
    }

    @Transactional
    public void guardar(Cita cita) {
        citaRepositorio.save(cita);
    }

    public Optional<Cita> buscarPorId(Long id) {
        return citaRepositorio.findById(id);
    }

    @Transactional
    public void eliminar(Long id) {
        citaRepositorio.deleteById(id);
    }

    @Transactional
    public void terminarCita(Long id) {
        citaRepositorio.findById(id).ifPresent(c -> {
            c.setTomada(true);
            citaRepositorio.save(c);
        });
    }

    public long contarPorUsuario(Usuario usuario) {
        return citaRepositorio.countByUsuario(usuario);
    }

    public long contarTodas() {
        return citaRepositorio.count();
    }
}
