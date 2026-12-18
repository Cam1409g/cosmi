package com.cosmi.service;

import com.cosmi.domain.Favorito;
import com.cosmi.repository.FavoritoRepository;
import com.cosmi.repository.ProductoRepository;
import com.cosmi.repository.UsuarioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FavoritoService {

    private final FavoritoRepository favoritoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    // HU12: consultar los favoritos de un cliente
    @Transactional(readOnly = true)
    public List<Favorito> getFavoritos(Integer idUsuario) {
        return favoritoRepository.findByUsuario_IdUsuario(idUsuario);
    }

    // HU12: comprobar si un producto ya está en favoritos
    @Transactional(readOnly = true)
    public boolean yaEsFavorito(Integer idUsuario, Integer idProducto) {
        return favoritoRepository.existsByUsuario_IdUsuarioAndProducto_IdProducto(
                idUsuario, idProducto);
    }

    // HU12: agregar un producto a favoritos
    @Transactional
    public boolean agregar(Integer idUsuario, Integer idProducto) {

        if (yaEsFavorito(idUsuario, idProducto)) {
            eliminar(idUsuario, idProducto);
            return false;
        }

        Favorito favorito = new Favorito();

        favorito.setUsuario(
                usuarioRepository.findById(idUsuario)
                        .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."))
        );

        favorito.setProducto(
                productoRepository.findById(idProducto)
                        .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado."))
        );

        favoritoRepository.save(favorito);
        return true;
    }

    // HU12: quitar un producto de favoritos
    @Transactional
    public void eliminar(Integer idUsuario, Integer idProducto) {
        favoritoRepository.deleteByUsuario_IdUsuarioAndProducto_IdProducto(
                idUsuario, idProducto);
    }
}
