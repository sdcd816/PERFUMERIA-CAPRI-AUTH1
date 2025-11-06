package com.perfumeria.auth.infrastructure.entry_points;


import com.perfumeria.auth.domain.model.Usuario;
import com.perfumeria.auth.domain.usecase.UsuarioUseCase;
import com.perfumeria.auth.infrastructure.driver_adapters.jpa_repository.UsuarioData;
import com.perfumeria.auth.infrastructure.entry_points.dto.LoginRequest;
import com.perfumeria.auth.infrastructure.mapper.UsuarioMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/perfumeria/usuario")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioMapper usuarioMapper;
    private final UsuarioUseCase usuarioUseCase;

    // ===============================
    // Crear usuario
    // ===============================
    @PostMapping("/save")
    public ResponseEntity<Usuario> saveUsuario(@Valid @RequestBody UsuarioData usuarioData) {
        Usuario usuario = usuarioMapper.toUsuario(usuarioData);
        Usuario usuarioGuardado = usuarioUseCase.guardarUsuario(usuario);
        return new ResponseEntity<>(usuarioGuardado, HttpStatus.OK);
    }

    // ===============================
    // Listar usuarios con paginación
    // ===============================
    @GetMapping("/usuarios")
    public ResponseEntity<List<Usuario>> listarUsuarios(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        List<Usuario> usuarios = usuarioUseCase.obtenerUsuarios(page, size);
        return ResponseEntity.ok(usuarios);
    }

    // ===============================
    // Buscar usuario por ID
    // ===============================
    @GetMapping("/{id_usuario}")
    public ResponseEntity<Usuario> findByIdUsuarios(@PathVariable Long id_usuario) {
        Usuario usuario = usuarioUseCase.buscarUsuarioPorId(id_usuario);
        return ResponseEntity.ok(usuario);
    }

    // ===============================
    // Actualizar usuario
    // ===============================
    @PutMapping("/update")
    public ResponseEntity<Usuario> actualizarUsuario(@Valid @RequestBody UsuarioData usuarioData) {
        Usuario usuario = usuarioMapper.toUsuario(usuarioData);
        Usuario usuarioActualizado = usuarioUseCase.actualizarUsuario(usuario);
        return new ResponseEntity<>(usuarioActualizado, HttpStatus.OK);
    }

    // ===============================
    // Eliminar usuario
    // ===============================
    @DeleteMapping("/delete/{id_usuario}")
    public ResponseEntity<String> deleteUsuarioById(@PathVariable Long id_usuario) {
        usuarioUseCase.eliminarUsuario(id_usuario);
        return new ResponseEntity<>("Usuario eliminado correctamente", HttpStatus.OK);
    }

    // ===============================
    // Login
    // ===============================
    @PostMapping("/login")
    public ResponseEntity<String> login(@Valid @RequestBody LoginRequest request) {
        String result = usuarioUseCase.iniciarSesion(request.getEmail(), request.getPassword());
        return ResponseEntity.ok(result);
    }
}
