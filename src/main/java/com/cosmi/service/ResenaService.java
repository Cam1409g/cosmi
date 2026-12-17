package com.cosmi.service;

import com.cosmi.domain.EstadoPedido;
import com.cosmi.domain.Resena;
import com.cosmi.repository.DetallePedidoRepository;
import com.cosmi.repository.ProductoRepository;
import com.cosmi.repository.ResenaRepository;
import com.cosmi.repository.UsuarioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// HU13: reseñas de productos
@Service
@RequiredArgsConstructor
public class ResenaService {

    private final ResenaRepository resenaRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public List<Resena> getResenas(Integer idProducto) {
        return resenaRepository.findByProductoIdProductoOrderByFechaDesc(idProducto);
    }

    //Promedio de las calificaciones (0 si no hay reseñas)
    public double getPromedio(List<Resena> resenas) {
        if (resenas.isEmpty()) {
            return 0;
        }
        int suma = 0;
        for (Resena r : resenas) {
            suma += r.getCalificacion();
        }
        return (double) suma / resenas.size();
    }

    //¿Compró el producto en un pedido entregado?
    @Transactional(readOnly = true)
    public boolean compro(Integer idUsuario, Integer idProducto) {
        return detallePedidoRepository.existsByPedidoUsuarioIdUsuarioAndProductoIdProductoAndPedidoEstado(
                idUsuario, idProducto, EstadoPedido.ENTREGADO);
    }

    //¿Ya dejó una reseña de este producto?
    @Transactional(readOnly = true)
    public boolean yaReseno(Integer idUsuario, Integer idProducto) {
        return resenaRepository.existsByProductoIdProductoAndUsuarioIdUsuario(idProducto, idUsuario);
    }

    //El mensaje de cada excepción es la clave de messages.properties
    @Transactional
    public void guardar(Integer idUsuario, Integer idProducto, Integer calificacion, String comentario) {
        if (calificacion == null || calificacion < 1 || calificacion > 5) {
            throw new IllegalArgumentException("resena.errorCalificacion");
        }
        if (yaReseno(idUsuario, idProducto)) {
            throw new IllegalStateException("resena.yaPublicada");
        }
        if (!compro(idUsuario, idProducto)) {
            throw new IllegalStateException("resena.noComprado");
        }
        Resena resena = new Resena();
        resena.setProducto(productoRepository.findById(idProducto).get());
        resena.setUsuario(usuarioRepository.findById(idUsuario).get());
        resena.setCalificacion(calificacion);
        if (comentario != null && comentario.isBlank()) {
            comentario = null;
        }
        resena.setComentario(comentario);
        resenaRepository.save(resena);
    }
}

