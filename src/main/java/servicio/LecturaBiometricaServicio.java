package servicio;

import modelo.LecturaBiometrica;
import modelo.Usuario;
import repositorio.LecturaBiometricaRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class LecturaBiometricaServicio {

    @Autowired
    private LecturaBiometricaRepositorio lecturaRepositorio;

    public List<LecturaBiometrica> listarPorUsuario(Usuario usuario) {
        return lecturaRepositorio.findByUsuarioOrderByFechaRegistroDesc(usuario);
    }

    /**
     * Retorna un mapa ordenado: idSesion → lectura representativa (para mostrar fecha y médico).
     * Con esto el historial muestra una fila por consulta.
     */
    public Map<Long, LecturaBiometrica> sesionesConRepresentativa(Usuario usuario) {
        List<Long> sesiones = lecturaRepositorio.findIdSesionesByUsuario(usuario);
        Map<Long, LecturaBiometrica> resultado = new LinkedHashMap<>();
        for (Long idSesion : sesiones) {
            LecturaBiometrica rep = lecturaRepositorio.findFirstByIdSesionOrderByFechaRegistroAsc(idSesion);
            if (rep != null) resultado.put(idSesion, rep);
        }
        return resultado;
    }

    /** Todas las lecturas de una sesión/consulta */
    public List<LecturaBiometrica> listarPorSesion(Long idSesion) {
        return lecturaRepositorio.findByIdSesionOrderByTipoAsc(idSesion);
    }

    /** Próximo idSesion: máximo actual + 1 (o 1 si no hay ninguno) */
    @Transactional
    public Long nuevaIdSesion() {
        return lecturaRepositorio.count() == 0 ? 1L :
               lecturaRepositorio.findAll().stream()
                   .mapToLong(l -> l.getIdSesion() == null ? 0 : l.getIdSesion())
                   .max().orElse(0L) + 1L;
    }

    @Transactional
    public void guardar(LecturaBiometrica lectura) {
        lecturaRepositorio.save(lectura);
    }

    public Optional<LecturaBiometrica> buscarPorId(Long id) {
        return lecturaRepositorio.findById(id);
    }

    @Transactional
    public void eliminar(Long id) {
        lecturaRepositorio.deleteById(id);
    }

    public long contarPorUsuario(Usuario usuario) {
        return lecturaRepositorio.countByUsuario(usuario);
    }
}
