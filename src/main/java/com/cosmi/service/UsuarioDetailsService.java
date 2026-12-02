package com.cosmi.service;

import com.cosmi.domain.Usuario;
import com.cosmi.repository.UsuarioRepository;
import jakarta.servlet.http.HttpSession;
import java.util.stream.Collectors;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("userDetailsService")
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final HttpSession session;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository, HttpSession session) {
        this.usuarioRepository = usuarioRepository;
        this.session = session;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {
        //Se busca el usuario de ese correo
        Usuario usuario = usuarioRepository.findByCorreoAndActivoTrue(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));
        //Si se encontró el usuario, guardamos el nombre
        session.removeAttribute("nombreUsuario");
        session.setAttribute("nombreUsuario", usuario.getNombre());
        //Se cargan los roles del usuario y se generan como roles de segurida
        var roles = usuario.getRoles().stream()
                .map(rol -> new SimpleGrantedAuthority("ROLE_" + rol.getRol()))
                .collect(Collectors.toSet());
        //Se retorna el usuario con la información
        return new User(usuario.getCorreo(), usuario.getContrasena(), roles);
    }
}