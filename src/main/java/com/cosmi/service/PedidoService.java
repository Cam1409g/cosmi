package com.cosmi.service;

import com.cosmi.domain.DetallePedido;
import com.cosmi.domain.EstadoPedido;
import com.cosmi.domain.Pedido;
import com.cosmi.domain.Producto;
import com.cosmi.repository.PedidoRepository;
import com.cosmi.repository.ProductoRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;

    @Transactional(readOnly = true)
    public List<Pedido> listarTodos() {
        return pedidoRepository.findAllByOrderByFechaDesc();
    }

    //HU18: pedidos filtrados por estado (si el estado es null, todos)
    @Transactional(readOnly = true)
    public List<Pedido> getPedidos(EstadoPedido estado) {
        if (estado == null) {
            return pedidoRepository.findAllByOrderByFechaDesc();
        }
        return pedidoRepository.findByEstadoOrderByFechaDesc(estado);
    }

    //HU18: un pedido por su id (para el detalle del admin)
    @Transactional(readOnly = true)
    public Optional<Pedido> getPedido(Integer idPedido) {
        return pedidoRepository.findById(idPedido);
    }

    //HU10: historial de pedidos del cliente
    @Transactional(readOnly = true)
    public List<Pedido> getPedidosUsuario(Integer idUsuario) {
        return pedidoRepository.findByUsuarioIdUsuarioOrderByFechaDesc(idUsuario);
    }

    // HU18: pone el pedido en el estado que eligió la admin.
    // Un pedido cancelado ya no cambia, y para cancelar se usa cancelar(),
    // porque además devuelve las existencias.
    @Transactional
    public void cambiarEstado(Integer idPedido, EstadoPedido nuevoEstado) {
        Pedido pedido = pedidoRepository.findById(idPedido).orElse(null);
        if (pedido == null) {
            throw new IllegalArgumentException("Pedido no existe");
        }
        if (pedido.getEstado() == EstadoPedido.CANCELADO || nuevoEstado == EstadoPedido.CANCELADO) {
            throw new IllegalStateException("Ese cambio de estado no se permite");
        }
        pedido.setEstado(nuevoEstado);
        pedidoRepository.save(pedido);
    }

    // HU18: cancela el pedido y devuelve las existencias a cada producto
    @Transactional
    public void cancelar(Integer idPedido) {
        Pedido pedido = pedidoRepository.findById(idPedido).orElse(null);
        if (pedido == null) {
            throw new IllegalArgumentException("Pedido no existe");
        }
        EstadoPedido actual = pedido.getEstado();
        if (actual != EstadoPedido.PENDIENTE && actual != EstadoPedido.EN_PREPARACION) {
            throw new IllegalStateException("El pedido ya no se puede cancelar");
        }
        for (DetallePedido d : pedido.getDetalles()) {
            Producto producto = productoRepository.findById(d.getProducto().getIdProducto()).orElse(null);
            if (producto != null) {
                producto.setExistencias(producto.getExistencias() + d.getCantidad());
                productoRepository.save(producto);
            }
        }
        pedido.setEstado(EstadoPedido.CANCELADO);
        pedidoRepository.save(pedido);
    }
}