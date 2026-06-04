package servicio;

import modelo.Medico;
import repositorio.MedicoRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MedicoServicio {

    @Autowired
    private MedicoRepositorio medicoRepositorio;

    public List<Medico> listarActivos() {
        return medicoRepositorio.findByActivoTrue();
    }

    public List<Medico> listarTodos() {
        return medicoRepositorio.findAll();
    }

    public List<String> listarEspecialidades() {
        return medicoRepositorio.findDistinctEspecialidadByActivoTrue();
    }

    public List<Medico> listarPorEspecialidad(String especialidad) {
        return medicoRepositorio.findByEspecialidadAndActivoTrue(especialidad);
    }

    public Optional<Medico> buscarPorId(Long id) {
        return medicoRepositorio.findById(id);
    }

    public void guardar(Medico medico) {
        medicoRepositorio.save(medico);
    }

    public void eliminar(Long id) {
        medicoRepositorio.deleteById(id);
    }

    public void toggleActivo(Long id) {
        medicoRepositorio.findById(id).ifPresent(m -> {
            m.setActivo(!m.isActivo());
            medicoRepositorio.save(m);
        });
    }
}
