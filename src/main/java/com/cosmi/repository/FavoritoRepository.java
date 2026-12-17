
package com.cosmi.repository;

import com.cosmi.domain.Favorito;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FavoritoRepository extends JpaRepository<Favorito, Integer> {

    // Buscar los favoritos de un usuario
    List<Favorito> findByUsuario_IdUsuario(Integer idUsuario);

    // Verificar si un producto ya está en favoritos
    boolean existsByUsuario_IdUsuarioAndProducto_IdProducto(
            Integer idUsuario, Integer idProducto);

    // Buscar un favorito específico
    Optional<Favorito> findByUsuario_IdUsuarioAndProducto_IdProducto(
            Integer idUsuario, Integer idProducto);

    // Eliminar un producto de los favoritos
    void deleteByUsuario_IdUsuarioAndProducto_IdProducto(
            Integer idUsuario, Integer idProducto);
}
