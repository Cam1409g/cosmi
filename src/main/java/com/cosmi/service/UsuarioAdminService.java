package com.cosmi.service;

import com.cosmi.domain.Rol;
import com.cosmi.domain.Usuario;
import com.cosmi.repository.RolRepository;
import com.cosmi.repository.UsuarioRepository;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// HU19: administración de usuarios (lista, cambio de rol, activar/desactivar)
@Service
@RequiredArgsConstructor
public class UsuarioAdminService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;

    // Datos que se muestran en la tabla (así no se depende de la carga perezosa de los roles)
    @Getter
    @AllArgsConstructor
    public static class UsuarioVista {

        private Integer idUsuario;
        private String nombre;
        private String correo;
        private String rol;
        private boolean activo;
    }

    @Transactional(readOnly = true)
    public List<UsuarioVista> listar() {
        List<UsuarioVista> lista = new ArrayList<>();
        for (Usuario u : usuarioRepository.findAll(Sort.by("nombre"))) {
            boolean esAdmin = u.getRoles().stream().anyMatch(r -> "ADMIN".equals(r.getRol()));
            String nombre = u.getNombre() + (u.getApellidos() == null ? "" : " " + u.getApellidos());
            lista.add(new UsuarioVista(u.getIdUsuario(), nombre, u.getCorreo(),
                    esAdmin ? "ADMIN" : "CLIENTE", u.isActivo()));
        }
        return lista;
    }

    // ADMIN queda con ADMIN y CLIENTE (igual que el admin de prueba); CLIENTE queda solo con CLIENTE
    @Transactional
    public void cambiarRol(Integer idUsuario, String rolNuevo, String correoActual) {
        if (!"ADMIN".equals(rolNuevo) && !"CLIENTE".equals(rolNuevo)) {
            throw new IllegalArgumentException("Rol no valido");
        }
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no existe"));
        if (usuario.getCorreo().equals(correoActual)) {
            throw new IllegalStateException("No puede modificar su propia cuenta");
        }
        Rol cliente = rolRepository.findByRol("CLIENTE")
                .orElseThrow(() -> new IllegalArgumentException("Rol CLIENTE no existe"));
        usuario.getRoles().clear();
        usuario.getRoles().add(cliente);
        if ("ADMIN".equals(rolNuevo)) {
            Rol admin = rolRepository.findByRol("ADMIN")
                    .orElseThrow(() -> new IllegalArgumentException("Rol ADMIN no existe"));
            usuario.getRoles().add(admin);
        }
        usuarioRepository.save(usuario);
    }

    // Activa o desactiva. El administrador no puede desactivarse a sí mismo
    @Transactional
    public void cambiarEstado(Integer idUsuario, String correoActual) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no existe"));
        if (usuario.getCorreo().equals(correoActual)) {
            throw new IllegalStateException("No puede modificar su propia cuenta");
        }
        usuario.setActivo(!usuario.isActivo());
        usuarioRepository.save(usuario);
    }
}
