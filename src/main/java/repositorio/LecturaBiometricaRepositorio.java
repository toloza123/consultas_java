package repositorio;

import modelo.LecturaBiometrica;
import modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LecturaBiometricaRepositorio extends JpaRepository<LecturaBiometrica, Long> {
    List<LecturaBiometrica> findByUsuarioOrderByFechaRegistroDesc(Usuario usuario);
    long countByUsuario(Usuario usuario);

    /** Todas las lecturas de una sesión específica */
    List<LecturaBiometrica> findByIdSesionOrderByTipoAsc(Long idSesion);

    /** IDs de sesión distintos de un paciente (para agrupar por consulta), orden desc */
    @Query("SELECT DISTINCT l.idSesion FROM LecturaBiometrica l WHERE l.usuario = :usuario ORDER BY l.idSesion DESC")
    List<Long> findIdSesionesByUsuario(@Param("usuario") Usuario usuario);

    /** Una lectura representativa por sesión (para mostrar la fecha) */
    LecturaBiometrica findFirstByIdSesionOrderByFechaRegistroAsc(Long idSesion);
}
