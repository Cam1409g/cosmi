package com.cosmi.service;

import com.cosmi.domain.Rol;
import com.cosmi.domain.Usuario;
import com.cosmi.repository.RolRepository;
import com.cosmi.repository.UsuarioRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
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
}
