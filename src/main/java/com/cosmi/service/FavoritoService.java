package com.cosmi.service;

import com.cosmi.domain.Favorito;
import com.cosmi.repository.FavoritoRepository;
import com.cosmi.repository.ProductoRepository;
import com.cosmi.repository.UsuarioRepository;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FavoritoService {

    private final FavoritoRepository favoritoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    // HU12: favoritos del cliente
    @Transactional(readOnly = true)
    public List<Favorito> getFavoritos(Integer idUsuario) {
        return favoritoRepository.findByUsuarioIdUsuarioOrderByIdFavoritoDesc(idUsuario);
    }

    // HU12: solo los id de los productos favoritos (para pintar los corazones del catálogo)
    @Transactional(readOnly = true)
    public Set<Integer> getIdsFavoritos(Integer idUsuario) {
        return getFavoritos(idUsuario).stream()
                .map(f -> f.getProducto().getIdProducto())
                .collect(Collectors.toSet());
    }

    // HU12: saber si un producto ya es favorito
    @Transactional(readOnly = true)
    public boolean esFavorito(Integer idUsuario, Integer idProducto) {
        return favoritoRepository.existsByUsuarioIdUsuarioAndProductoIdProducto(idUsuario, idProducto);
    }

    // HU12: si el producto ya es favorito lo quita; si no, lo agrega.
    // Devuelve true si quedó agregado y false si se quitó.
    @Transactional
    public boolean alternar(Integer idUsuario, Integer idProducto) {
        if (esFavorito(idUsuario, idProducto)) {
            quitar(idUsuario, idProducto);
            return false;
        }
        Favorito favorito = new Favorito();
        favorito.setUsuario(usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado.")));
        favorito.setProducto(productoRepository.findById(idProducto)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado.")));
        favoritoRepository.save(favorito);
        return true;
    }

    // HU12: quitar un producto de favoritos
    @Transactional
    public void quitar(Integer idUsuario, Integer idProducto) {
        favoritoRepository.deleteByUsuarioIdUsuarioAndProductoIdProducto(idUsuario, idProducto);
    }
}

