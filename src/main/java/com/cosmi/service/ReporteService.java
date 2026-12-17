package com.cosmi.service;

import com.cosmi.domain.DetallePedido;
import com.cosmi.domain.EstadoPedido;
import com.cosmi.domain.ProductoVendido;
import com.cosmi.repository.DetallePedidoRepository;
import com.cosmi.repository.PedidoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// HU20: reportes de ventas por rango de fechas (los pedidos cancelados no cuentan)
@Service
@RequiredArgsConstructor
public class ReporteService {

    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;

    // La fecha "hasta" se incluye completa: se consulta hasta el inicio del día siguiente
    private LocalDateTime inicio(LocalDate desde) {
        return desde.atStartOfDay();
    }

    private LocalDateTime fin(LocalDate hasta) {
        return hasta.plusDays(1).atStartOfDay();
    }

    @Transactional(readOnly = true)
    public BigDecimal totalVendido(LocalDate desde, LocalDate hasta) {
        BigDecimal total = pedidoRepository.totalVendido(inicio(desde), fin(hasta), EstadoPedido.CANCELADO);
        if (total == null) {
            return BigDecimal.ZERO;
        }
        return total;
    }

    @Transactional(readOnly = true)
    public long cantidadPedidos(LocalDate desde, LocalDate hasta) {
        return pedidoRepository.cantidadPedidos(inicio(desde), fin(hasta), EstadoPedido.CANCELADO);
    }

    @Transactional(readOnly = true)
    public List<ProductoVendido> top5Productos(LocalDate desde, LocalDate hasta) {
        var detalles = detallePedidoRepository.findByPedidoFechaBetweenAndPedidoEstadoNot(
                inicio(desde), fin(hasta), EstadoPedido.CANCELADO);

        //Se suman las unidades vendidas de cada producto
        List<ProductoVendido> lista = new ArrayList<>();
        for (DetallePedido d : detalles) {
            ProductoVendido encontrado = null;
            for (ProductoVendido pv : lista) {
                if (pv.getIdProducto().equals(d.getProducto().getIdProducto())) {
                    encontrado = pv;
                }
            }
            if (encontrado == null) {
                encontrado = new ProductoVendido();
                encontrado.setIdProducto(d.getProducto().getIdProducto());
                encontrado.setNombre(d.getProducto().getNombre());
                lista.add(encontrado);
            }
            encontrado.setCantidad(encontrado.getCantidad() + d.getCantidad());
        }

        //De mayor a menor y solo los primeros 5
        lista.sort((a, b) -> b.getCantidad() - a.getCantidad());
        if (lista.size() > 5) {
            return lista.subList(0, 5);
        }
        return lista;
    }
}
