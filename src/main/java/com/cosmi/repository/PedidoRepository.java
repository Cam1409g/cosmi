package com.cosmi.repository;

import com.cosmi.domain.EstadoPedido;
import com.cosmi.domain.Pedido;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    List<Pedido> findAllByOrderByFechaDesc();

    //HU18: pedidos de un estado, los más recientes primero (filtro del admin)
    List<Pedido> findByEstadoOrderByFechaDesc(EstadoPedido estado);

    //HU10: pedidos de un cliente, los más recientes primero
    List<Pedido> findByUsuarioIdUsuarioOrderByFechaDesc(Integer idUsuario);

    // HU20: total vendido en el rango [desde, hasta), sin contar los pedidos del estado excluido (CANCELADO)
    @Query("select sum(p.total) from Pedido p "
            + "where p.fecha >= :desde and p.fecha < :hasta and p.estado <> :excluido")
    BigDecimal totalVendido(@Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta,
            @Param("excluido") EstadoPedido excluido);

    // HU20: cantidad de pedidos en el rango, sin contar los cancelados
    @Query("select count(p) from Pedido p "
            + "where p.fecha >= :desde and p.fecha < :hasta and p.estado <> :excluido")
    long cantidadPedidos(@Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta,
            @Param("excluido") EstadoPedido excluido);
}
