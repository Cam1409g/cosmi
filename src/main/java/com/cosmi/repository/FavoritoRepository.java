package com.cosmi.repository;

import com.cosmi.domain.Favorito;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FavoritoRepository extends JpaRepository<Favorito, Integer> {

    // HU12: favoritos de un cliente, del más nuevo al más viejo
    public List<Favorito> findByUsuarioIdUsuarioOrderByIdFavoritoDesc(Integer idUsuario);

    // HU12: saber si un producto ya está en los favoritos del cliente
    public boolean existsByUsuarioIdUsuarioAndProductoIdProducto(Integer idUsuario, Integer idProducto);

    // HU12: quitar un producto de los favoritos del cliente
    public void deleteByUsuarioIdUsuarioAndProductoIdProducto(Integer idUsuario, Integer idProducto);
}


