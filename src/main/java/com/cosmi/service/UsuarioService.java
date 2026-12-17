package com.cosmi.service;

import com.cosmi.domain.Rol;
import com.cosmi.domain.Usuario;
import com.cosmi.repository.RolRepository;
import com.cosmi.repository.UsuarioRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public boolean correoExiste(String correo) {
        return usuarioRepository.existsByCorreo(correo);
    }

    @Transactional(readOnly = true)
    public Integer getIdUsuario(String correo) {
        return usuarioRepository.findByCorreo(correo).get().getIdUsuario();
    }

    @Transactional
    public Usuario registrar(Usuario u) {
        u.setIdUsuario(null);
        u.setActivo(true);

        if (u.getTipoPiel() != null && u.getTipoPiel().isBlank()) {
            u.setTipoPiel(null);
        }

        u.setContrasena(passwordEncoder.encode(u.getContrasena()));
        
        Optional<Rol> rolOpt = rolRepository.findByRol("CLIENTE");
        if (rolOpt.isEmpty()) {
            throw new RuntimeException("Rol no encontrado.");
        }
        u.getRoles().add(rolOpt.get());
        return usuarioRepository.save(u);
    }
    
    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuario(Integer idUsuario) {
        // Obtención del usuario autenticado
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(idUsuario);
        if (!usuarioOpt.isEmpty()
                && !usuarioOpt.get().getCorreo().equals(auth.getName())
                && !auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"))) {
            return Optional.empty();
        }
        return usuarioOpt;
    }

    @Transactional(readOnly = true)
    public Integer getIdUsuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return getIdUsuario(auth.getName());
    }

    @Transactional
    public void actualizarPerfil(Usuario datos) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Usuario usuario = usuarioRepository.findByCorreo(auth.getName()).get();
        usuario.setNombre(datos.getNombre());
        usuario.setApellidos(datos.getApellidos());
        usuario.setTelefono(datos.getTelefono());
        if (datos.getTipoPiel() == null || datos.getTipoPiel().isBlank()) {
            usuario.setTipoPiel(null);
        } else {
            usuario.setTipoPiel(datos.getTipoPiel());
        }
        usuarioRepository.save(usuario);
    }
    
    //-------------------------------------------------------------
    // Recordar contraseña (igual que en tienda: clave temporal + usuario inactivo)
    //-------------------------------------------------------------
    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuarioPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo);
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuarioPorCorreoYContrasena(String correo,
            String contrasena) {
        return usuarioRepository.findByCorreoAndContrasena(correo, contrasena);
    }

    @Transactional
    public Usuario save(Usuario usuario, boolean encriptaClave) {
        //Se valida que la clave venga con valor...
        if (usuario.getContrasena() == null || usuario.getContrasena().isBlank()) {
            throw new IllegalArgumentException("La contraseña es obligatoria.");
        }
        //La primera vez como es activación no se encripta...
        usuario.setContrasena(encriptaClave ? passwordEncoder.encode(usuario.getContrasena()) : usuario.getContrasena());
        return usuarioRepository.save(usuario);
    }

    //-------------------------------------------------------------
    // HU19: administración de usuarios (lista, buscador, rol y estado)
    //-------------------------------------------------------------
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
