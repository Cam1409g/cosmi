package com.cosmi.service;

import com.cosmi.domain.Rol;
import com.cosmi.domain.Usuario;
import com.cosmi.repository.RolRepository;
import com.cosmi.repository.UsuarioRepository;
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

    //Se busca el id del usuario que inició sesión, por medio de su correo
    @Transactional(readOnly = true)
    public Integer getIdUsuario(String correo) {
        return usuarioRepository.findByCorreo(correo).get().getIdUsuario();
    }

    @Transactional
    public Usuario registrar(Usuario u) {
        u.setIdUsuario(null);
        u.setActivo(true);

        //Si no se escogió un tipo de piel, se guarda vacío
        if (u.getTipoPiel() != null && u.getTipoPiel().isBlank()) {
            u.setTipoPiel(null);
        }

        u.setContrasena(passwordEncoder.encode(u.getContrasena()));

        //Si se está creando el usuario, se le asigna el rol por defecto "CLIENTE"
        Optional<Rol> rolOpt = rolRepository.findByRol("CLIENTE");
        if (rolOpt.isEmpty()) {
            throw new RuntimeException("Rol no encontrado.");
        }
        u.getRoles().add(rolOpt.get());
        return usuarioRepository.save(u);
    }
    
        //-------------------------------------------------------------
    // Mi perfil
    //-------------------------------------------------------------
    //Solo entrega al usuario que inició sesión (o a cualquiera si quien consulta es administrador)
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
        // Obtención del usuario autenticado
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return getIdUsuario(auth.getName());
    }

    //Solo se cambian los datos del perfil del usuario que inició sesión
    @Transactional
    public void actualizarPerfil(Usuario datos) {
        // Obtención del usuario autenticado
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Usuario usuario = usuarioRepository.findByCorreo(auth.getName()).get();
        usuario.setNombre(datos.getNombre());
        usuario.setApellidos(datos.getApellidos());
        usuario.setTelefono(datos.getTelefono());
        //Si no se escogió un tipo de piel, se guarda vacío
        if (datos.getTipoPiel() == null || datos.getTipoPiel().isBlank()) {
            usuario.setTipoPiel(null);
        } else {
            usuario.setTipoPiel(datos.getTipoPiel());
        }
        usuarioRepository.save(usuario);
    }
    
}