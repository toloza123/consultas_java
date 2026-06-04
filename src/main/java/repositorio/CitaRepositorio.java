package repositorio;

import modelo.Cita;
import modelo.Medico;
import modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CitaRepositorio extends JpaRepository<Cita, Long> {
    List<Cita> findByUsuarioOrderByFechaAsc(Usuario usuario);
    List<Cita> findAllByOrderByFechaAsc();
    List<Cita> findByMedicoOrderByFechaAsc(Medico medico);
    List<Cita> findByMedicoIdAndFechaBetween(Long medicoId, LocalDateTime inicio, LocalDateTime fin);
    long countByUsuario(Usuario usuario);
}
