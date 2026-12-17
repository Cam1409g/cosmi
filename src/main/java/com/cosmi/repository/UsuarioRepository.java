package com.cosmi.repository;

import com.cosmi.domain.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByCorreo(String correo);

    boolean existsByCorreo(String correo);

    public Optional<Usuario> findByCorreoAndActivoTrue(String correo);

    public Optional<Usuario> findByCorreoAndContrasena(String correo, String contrasena);

    //HU19: lista de usuarios y buscador por nombre o correo
    public List<Usuario> findAllByOrderByNombreAsc();

    public List<Usuario> findByNombreContainingIgnoreCaseOrCorreoContainingIgnoreCaseOrderByNombreAsc(String nombre, String correo);

    //HU19: usuarios que tienen un rol (para saber quiénes son ADMIN)
    public List<Usuario> findByRolesRol(String rol);

}

