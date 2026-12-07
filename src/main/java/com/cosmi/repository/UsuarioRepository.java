package com.cosmi.repository;

import com.cosmi.domain.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByCorreo(String correo);

    boolean existsByCorreo(String correo);

    public Optional<Usuario> findByCorreoAndActivoTrue(String correo);

    public Optional<Usuario> findByCorreoAndContrasena(String correo, String contrasena);

}
