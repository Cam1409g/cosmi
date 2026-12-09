package com.cosmi.service;

import com.cosmi.domain.DetallePedido;
import com.cosmi.domain.Item;
import com.cosmi.domain.Pedido;
import com.cosmi.domain.Producto;
import com.cosmi.domain.Usuario;
import com.cosmi.repository.DetallePedidoRepository;
import com.cosmi.repository.PedidoRepository;
import com.cosmi.repository.ProductoRepository;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CarritoService {

    private static final String ATTRIBUTE_CARRITO = "carrito";

    private final ProductoRepository productoRepository;
    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;

    public List<Item> obtenerCarrito(HttpSession session) {
        @SuppressWarnings("unchecked")
        List<Item> carrito = (List<Item>) session.getAttribute(ATTRIBUTE_CARRITO);
        if (carrito == null) {
            carrito = new ArrayList<>();
        }
        return carrito;
    }

    public void guardarCarrito(HttpSession session, List<Item> carrito) {
        session.setAttribute(ATTRIBUTE_CARRITO, carrito);
    }

    //HU6: agregar producto. Si ya está en el carrito, suma la cantidad.
    public void agregarProducto(List<Item> carrito, Integer idProducto, int cantidad) {
        if (cantidad < 1) {
            throw new IllegalArgumentException("Cantidad inválida.");
        }
        //Buscar en BD
        Producto producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado."));
        if (!producto.isActivo()) {
            throw new IllegalArgumentException("Producto no disponible.");
        }

        // Si existe..
        Optional<Item> itemExistente = carrito.stream()
                .filter(i -> i.getProducto().getIdProducto().equals(idProducto))
                .findFirst();

        if (itemExistente.isPresent()) {
            Item item = itemExistente.get();
            int nuevaCantidad = item.getCantidad() + cantidad;

            if (nuevaCantidad > producto.getExistencias()) {
                throw new IllegalStateException("Existencias insuficientes.");
            }
            item.setCantidad(nuevaCantidad);
        } else {
            if (cantidad > producto.getExistencias()) {
                throw new IllegalStateException("Existencias insuficientes.");
            }

            // Crear y añadir nuevo producto
            Item nuevoItem = new Item();
            nuevoItem.setProducto(producto);
            nuevoItem.setCantidad(cantidad);
            nuevoItem.setPrecioHistorico(producto.getPrecio()); // Capturar precio actual
            carrito.add(nuevoItem);
        }
    }

    //HU7: quitar un producto del carrito
    public void eliminarItem(List<Item> carrito, Integer idProducto) {
        carrito.removeIf(item -> item.getProducto().getIdProducto().equals(idProducto));
    }

    //HU7: cambiar la cantidad de un producto
    public void actualizarCantidad(List<Item> carrito, Integer idProducto, int nuevaCantidad) {
        if (nuevaCantidad <= 0) {
            eliminarItem(carrito, idProducto);
            return;
        }

        Optional<Item> itemExistente = carrito.stream()
                .filter(i -> i.getProducto().getIdProducto().equals(idProducto))
                .findFirst();

        if (itemExistente.isPresent()) {
            Item item = itemExistente.get();
            Producto producto = item.getProducto();

            if (nuevaCantidad > producto.getExistencias()) {
                throw new IllegalStateException("Existencias insuficientes.");
            }
            item.setCantidad(nuevaCantidad);
        }
    }

    public BigDecimal calcularTotal(List<Item> carrito) {
        // Sumar todos los subtotales de la lista
        return carrito.stream()
                .map(Item::getSubTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void limpiarCarrito(HttpSession session) {
        List<Item> carrito = obtenerCarrito(session);
        if (carrito != null) {
            carrito.clear();
        }
        guardarCarrito(session, carrito);
    }

    //HU8: se realiza el pedido, si algo falla no se guarda nada
    @Transactional
    public Pedido procesarCompra(List<Item> carrito, Usuario usuario) {
        if (carrito == null || carrito.isEmpty()) {
            throw new IllegalArgumentException("El carrito está vacío.");
        }

        // Crear pedido
        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setFecha(LocalDateTime.now());
        pedido.setTotal(calcularTotal(carrito));
        pedido = pedidoRepository.save(pedido); // Se guarda para obtener el idPedido

        //Rebaja las existencias...
        for (Item item : carrito) {
            // a. Verificar existencias antes de guardar (doble chequeo)
            Producto producto = productoRepository.findById(item.getProducto().getIdProducto()).get();
            if (!producto.isActivo() || item.getCantidad() > producto.getExistencias()) {
                throw new IllegalStateException("El producto " + producto.getNombre() + " ya no tiene existencias suficientes.");
            }
            DetallePedido detalle = new DetallePedido();
            detalle.setPedido(pedido);
            detalle.setProducto(producto);
            detalle.setPrecioUnitario(item.getPrecioHistorico());
            detalle.setCantidad(item.getCantidad());
            detallePedidoRepository.save(detalle);
            producto.setExistencias(producto.getExistencias() - item.getCantidad());
            productoRepository.save(producto);
        }
        return pedido;
    }
}