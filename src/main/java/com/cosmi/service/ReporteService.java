package com.cosmi.service;

import com.cosmi.domain.EstadoPedido;
import com.cosmi.repository.DetallePedidoRepository;
import com.cosmi.repository.DetallePedidoRepository.ProductoVendido;
import com.cosmi.repository.PedidoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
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
        return total == null ? BigDecimal.ZERO : total;
    }

    @Transactional(readOnly = true)
    public long cantidadPedidos(LocalDate desde, LocalDate hasta) {
        return pedidoRepository.cantidadPedidos(inicio(desde), fin(hasta), EstadoPedido.CANCELADO);
    }

    @Transactional(readOnly = true)
    public List<ProductoVendido> top5Productos(LocalDate desde, LocalDate hasta) {
        return detallePedidoRepository.productosMasVendidos(inicio(desde), fin(hasta),
                EstadoPedido.CANCELADO, PageRequest.of(0, 5));
    }
}
