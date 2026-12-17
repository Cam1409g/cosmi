package com.cosmi.service;

import com.cosmi.domain.Rol;
import com.cosmi.domain.Usuario;
import com.cosmi.repository.RolRepository;
import com.cosmi.repository.UsuarioRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// HU19: administración de usuarios (lista, buscador, cambio de rol, activar/desactivar)
@Service
@RequiredArgsConstructor
public class UsuarioAdminService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;

    @Transactional(readOnly = true)
    public List<Usuario> getUsuarios(String buscar) {
        if (buscar == null || buscar.isBlank()) {
            return usuarioRepository.findAllByOrderByNombreAsc();
        }
        return usuarioRepository.findByNombreContainingIgnoreCaseOrCorreoContainingIgnoreCaseOrderByNombreAsc(buscar, buscar);
    }

    // Ids de los usuarios que tienen el rol ADMIN (para marcar el select)
    @Transactional(readOnly = true)
    public List<Integer> getIdsAdmin() {
        List<Integer> ids = new ArrayList<>();
        for (Usuario u : usuarioRepository.findByRolesRol("ADMIN")) {
            ids.add(u.getIdUsuario());
        }
        return ids;
    }

    // ADMIN queda con ADMIN y CLIENTE; CLIENTE queda solo con CLIENTE
    @Transactional
    public void cambiarRol(Integer idUsuario, String rolNuevo, String correoActual) {
        if (!"ADMIN".equals(rolNuevo) && !"CLIENTE".equals(rolNuevo)) {
            throw new IllegalArgumentException("Rol no válido");
        }
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(idUsuario);
        if (usuarioOpt.isEmpty()) {
            throw new IllegalArgumentException("El usuario no existe");
        }
        Usuario usuario = usuarioOpt.get();
        if (usuario.getCorreo().equals(correoActual)) {
            throw new IllegalStateException("No puede modificar su propia cuenta");
        }
        Rol cliente = rolRepository.findByRol("CLIENTE").get();
        usuario.getRoles().clear();
        usuario.getRoles().add(cliente);
        if ("ADMIN".equals(rolNuevo)) {
            Rol admin = rolRepository.findByRol("ADMIN").get();
            usuario.getRoles().add(admin);
        }
        usuarioRepository.save(usuario);
    }

    // Activa o desactiva. El administrador no puede desactivarse a sí mismo
    @Transactional
    public void cambiarEstado(Integer idUsuario, String correoActual) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(idUsuario);
        if (usuarioOpt.isEmpty()) {
            throw new IllegalArgumentException("El usuario no existe");
        }
        Usuario usuario = usuarioOpt.get();
        if (usuario.getCorreo().equals(correoActual)) {
            throw new IllegalStateException("No puede modificar su propia cuenta");
        }
        usuario.setActivo(!usuario.isActivo());
        usuarioRepository.save(usuario);
    }
}