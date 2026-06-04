package servicio;

import modelo.Usuario;
import java.util.List;
import java.util.Optional;

public interface IUsuarioServicio {
    void registrar(Usuario usuario);
    void registrarConRol(String nombre, String correo, String contrasena, String rol);
    Optional<Usuario> buscarPorCorreo(String correo);
    boolean existeCorreo(String correo);
    List<Usuario> listarUsuarios();
    List<Usuario> listarPacientes();
    Optional<Usuario> buscarPorId(Long id);
    void eliminar(Long id);
    void actualizarActivo(Long id, boolean activo);
    long contarUsuarios();
}
