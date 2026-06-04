package repositorio;

import modelo.Medico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicoRepositorio extends JpaRepository<Medico, Long> {

    List<Medico> findByEspecialidadAndActivoTrue(String especialidad);

    List<Medico> findByActivoTrue();

    @Query("SELECT DISTINCT m.especialidad FROM Medico m WHERE m.activo = true ORDER BY m.especialidad")
    List<String> findDistinctEspecialidadByActivoTrue();
}
