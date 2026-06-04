package servicio;

import modelo.Usuario;
import repositorio.UsuarioRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UsuarioServicio implements IUsuarioServicio {

    @Autowired private UsuarioRepositorio usuarioRepositorio;
    @Autowired private PasswordEncoder passwordEncoder;

    @Override
    public void registrar(Usuario usuario) {
        usuario.setContrasena(passwordEncoder.encode(usuario.getContrasena()));
        usuario.setRol("ROLE_PACIENTE");
        usuario.setActivo(true);
        usuario.setFechaRegistro(LocalDateTime.now());
        usuarioRepositorio.save(usuario);
    }

    @Override
    public void registrarConRol(String nombre, String correo, String contrasena, String rol) {
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setCorreo(correo);
        u.setContrasena(passwordEncoder.encode(contrasena));
        u.setRol(rol);
        u.setActivo(true);
        u.setFechaRegistro(LocalDateTime.now());
        usuarioRepositorio.save(u);
    }

    @Override
    public Optional<Usuario> buscarPorCorreo(String correo) {
        return usuarioRepositorio.findByCorreo(correo);
    }

    @Override
    public boolean existeCorreo(String correo) {
        return usuarioRepositorio.existsByCorreo(correo);
    }

    @Override
    public List<Usuario> listarUsuarios() {
        return usuarioRepositorio.findAll();
    }

    @Override
    public List<Usuario> listarPacientes() {
        return usuarioRepositorio.findByRol("ROLE_PACIENTE");
    }

    @Override
    public Optional<Usuario> buscarPorId(Long id) {
        return usuarioRepositorio.findById(id);
    }

    @Override
    public void eliminar(Long id) {
        usuarioRepositorio.deleteById(id);
    }

    @Override
    public void actualizarActivo(Long id, boolean activo) {
        usuarioRepositorio.findById(id).ifPresent(u -> {
            u.setActivo(activo);
            usuarioRepositorio.save(u);
        });
    }

    @Override
    public long contarUsuarios() {
        return usuarioRepositorio.count();
    }
}
