package com.cosmi.repository;

import com.cosmi.domain.DetallePedido;
import com.cosmi.domain.EstadoPedido;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Integer> {

    // Fila del reporte de productos más vendidos
    interface ProductoVendido {

        String getNombre();

        Long getCantidad();

        BigDecimal getIngresos();
    }

    // HU20: productos más vendidos en el rango [desde, hasta), sin contar pedidos cancelados.
    // El top 5 se pide con PageRequest.of(0, 5)
    @Query("select pr.nombre as nombre, sum(d.cantidad) as cantidad, "
            + "sum(d.cantidad * d.precioUnitario) as ingresos "
            + "from DetallePedido d join d.producto pr join d.pedido pe "
            + "where pe.fecha >= :desde and pe.fecha < :hasta and pe.estado <> :excluido "
            + "group by pr.idProducto, pr.nombre "
            + "order by sum(d.cantidad) desc, pr.nombre asc")
    List<ProductoVendido> productosMasVendidos(@Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta,
            @Param("excluido") EstadoPedido excluido,
            Pageable pageable);
}
