package com.cosmi.repository;

import com.cosmi.domain.DetallePedido;
import com.cosmi.domain.EstadoPedido;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Integer> {

    //HU13: para saber si el usuario compró el producto en un pedido con ese estado
    public boolean existsByPedidoUsuarioIdUsuarioAndProductoIdProductoAndPedidoEstado(Integer idUsuario, Integer idProducto, EstadoPedido estado);

    //HU20: detalles de pedidos en un rango de fechas, sin contar un estado (CANCELADO)
    public List<DetallePedido> findByPedidoFechaBetweenAndPedidoEstadoNot(LocalDateTime desde, LocalDateTime hasta, EstadoPedido estado);
}

