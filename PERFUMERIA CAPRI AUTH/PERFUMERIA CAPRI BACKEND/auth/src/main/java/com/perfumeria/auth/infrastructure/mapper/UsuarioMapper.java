package com.perfumeria.auth.infrastructure.mapper;

import com.perfumeria.auth.domain.model.Usuario;
import com.perfumeria.auth.infrastructure.driver_adapters.jpa_repository.UsuarioData;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {

    public Usuario toUsuario (UsuarioData usuariodata) {
        return new Usuario(
                usuariodata.getId_usuario(),
                usuariodata.getNombre(),
                usuariodata.getEmail(),
                usuariodata.getPassword(),
                usuariodata.getRole(),
                usuariodata.getFecha_creacion()
        );

    }

    public UsuarioData toData (Usuario usuario) {
        return new UsuarioData(
                usuario.getId_usuario(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getPassword(),
                usuario.getRole(),
                usuario.getFecha_creacion()
        );
    }
}
