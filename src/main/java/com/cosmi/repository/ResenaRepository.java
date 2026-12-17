package com.cosmi.repository;

import com.cosmi.domain.Resena;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResenaRepository extends JpaRepository<Resena, Integer> {

    //HU13: reseñas de un producto, las más nuevas primero
    public List<Resena> findByProductoIdProductoOrderByFechaDesc(Integer idProducto);

    //HU13: para saber si el usuario ya reseñó ese producto
    public boolean existsByProductoIdProductoAndUsuarioIdUsuario(Integer idProducto, Integer idUsuario);
}
