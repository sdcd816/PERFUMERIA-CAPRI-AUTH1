package com.perfumeria.auth.domain.usecase;

import com.perfumeria.auth.domain.exception.CampoObligatorioException;
import com.perfumeria.auth.domain.exception.CredencialesInvalidasException;
import com.perfumeria.auth.domain.exception.EmailDuplicadoException;
import com.perfumeria.auth.domain.exception.UsuarioNoEncontradoException;
import com.perfumeria.auth.domain.model.Usuario;
import com.perfumeria.auth.domain.model.gateway.EncrypterGateway;
import com.perfumeria.auth.domain.model.gateway.UsuarioGateway;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class UsuarioUseCase {

    private final UsuarioGateway usuarioGateway;
    private final EncrypterGateway encrypterGateway;

    public Usuario guardarUsuario(Usuario usuario) {
        if (usuario.getNombre() == null || usuario.getPassword() == null) {
            throw new CampoObligatorioException("El nombre y la contraseña son obligatorios");
        }

        if (usuarioGateway.buscarUsuarioPorEmail(usuario.getEmail()) != null) {
            throw new EmailDuplicadoException("El email ya está registrado");
        }

        // 🔹 Asignar rol por defecto si no se envía
        if (usuario.getRole() == null || usuario.getRole().isBlank()) {
            usuario.setRole("USER");
        }

        usuario.setPassword(encrypterGateway.encrypt(usuario.getPassword()));
        return usuarioGateway.guardarUsuario(usuario);
    }

    public Usuario buscarUsuarioPorId(Long id_usuario) {
        Usuario usuario = usuarioGateway.buscarUsuarioPorId(id_usuario);
        if (usuario == null) {
            throw new UsuarioNoEncontradoException("Usuario no encontrado con ID: " + id_usuario);
        }
        return usuario;
    }

    public Usuario actualizarUsuario(Usuario usuario) {

        if (usuario.getId_usuario() == null) {
            throw new CampoObligatorioException("El ID del usuario es obligatorio para actualizar");
        }

        // Buscar usuario existente
        Usuario usuarioExistente;
        try {
            usuarioExistente = usuarioGateway.buscarUsuarioPorId(usuario.getId_usuario());
        } catch (UsuarioNoEncontradoException e) {
            throw new UsuarioNoEncontradoException("No se encontró el usuario con ID: " + usuario.getId_usuario());
        }

        if (usuarioExistente == null) {
            throw new UsuarioNoEncontradoException("No se encontró el usuario con ID: " + usuario.getId_usuario());
        }

        // Validar email duplicado si se cambia
        if (!usuario.getEmail().equalsIgnoreCase(usuarioExistente.getEmail())) {
            try {
                Usuario existente = usuarioGateway.buscarUsuarioPorEmail(usuario.getEmail());
                if (existente != null) {
                    throw new EmailDuplicadoException("El email ya está registrado por otro usuario");
                }
            } catch (UsuarioNoEncontradoException e) {
                // Si no existe, se puede usar
            }
        }

        // Mantener la fecha original
        usuario.setFecha_creacion(usuarioExistente.getFecha_creacion());

        // Rol por defecto
        if (usuario.getRole() == null || usuario.getRole().isBlank()) {
            usuario.setRole(usuarioExistente.getRole() != null ? usuarioExistente.getRole() : "USER");
        }

        // Encriptar nueva contraseña
        String passwordEncrypt = encrypterGateway.encrypt(usuario.getPassword());
        usuario.setPassword(passwordEncrypt);

        return usuarioGateway.actualizarUsuario(usuario);
    }


    public void eliminarUsuario(Long id_usuario) {
        Usuario usuario = usuarioGateway.buscarUsuarioPorId(id_usuario);
        if (usuario == null) {
            throw new UsuarioNoEncontradoException("No se puede eliminar. Usuario no encontrado con ID: " + id_usuario);
        }
        usuarioGateway.eliminarUsuario(id_usuario);
    }

    public String iniciarSesion(String email, String password) {
        Usuario usuario = usuarioGateway.buscarUsuarioPorEmail(email);
        if (usuario == null) {
            throw new UsuarioNoEncontradoException("Usuario no encontrado");
        }

        if (!encrypterGateway.checkPass(password, usuario.getPassword())) {
            throw new CredencialesInvalidasException("Credenciales incorrectas");
        }

        return "Login exitoso. Bienvenido " + usuario.getNombre();
    }

    public List<Usuario> obtenerUsuarios(int page, int size) {
        return usuarioGateway.obtenerUsuarios(page, size);
    }
}
