package com.cosmi.controller;

import com.cosmi.service.CategoriaService;
import com.cosmi.service.FavoritoService;
import com.cosmi.service.ProductoService;
import com.cosmi.service.ResenaService;
import com.cosmi.service.UsuarioService;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
@RequestMapping("/consultas")
public class ConsultaController {

    private final ProductoService productoService;
    private final CategoriaService categoriaService;
    private final MessageSource messageSource;
    private final ResenaService resenaService;
    private final UsuarioService usuarioService;
    private final FavoritoService favoritoService;

    // HU3 y HU12: página del catálogo con todos los productos activos
    @GetMapping("/listado")
    public String listado(Model model) {

        var productos = productoService.getProductos(true);
        model.addAttribute("productos", productos);

        var categorias = categoriaService.getCategorias(true);
        model.addAttribute("categorias", categorias);

        cargarFavoritos(model);

        return "consultas/listado";
    }

    //HU3: búsqueda de productos por nombre
    @GetMapping("/buscar")
    public String buscar(@RequestParam(required = false) String nombre, Model model) {
        if (nombre == null || nombre.isBlank()) { //no escribió nada
            model.addAttribute("errorConsulta", messageSource.getMessage("busqueda.vacia", null, Locale.getDefault()));
            model.addAttribute("productos", productoService.getProductos(true));
        } else {
            model.addAttribute("productos", productoService.buscarPorNombre(nombre));
            model.addAttribute("nombre", nombre);
        }
        var categorias = categoriaService.getCategorias(true);
        model.addAttribute("categorias", categorias);
        cargarFavoritos(model);
        return "consultas/listado";
    }

    //HU3 y HU5: filtros por categoría, tipo de piel y rango de precio
    @GetMapping("/filtrar")
    public String filtrar(@RequestParam(required = false) Integer idCategoria,
            @RequestParam(required = false) String tipoPiel,
            @RequestParam(required = false) Double precioInf,
            @RequestParam(required = false) Double precioSup,
            Model model) {
        //Si no se indicó un precio se usa el rango completo
        double inferior = 0;
        double superior = 999999999;
        if (precioInf != null) {
            inferior = precioInf;
        }
        if (precioSup != null) {
            superior = precioSup;
        }
        String piel = tipoPiel;
        if (piel != null && piel.isBlank()) {
            piel = null;
        }

        if (inferior > superior) {
            model.addAttribute("errorConsulta", messageSource.getMessage("consulta.error", null, Locale.getDefault()));
            model.addAttribute("productos", new ArrayList<>());
        } else {
            var productos = productoService.consultaFiltros(idCategoria, piel, inferior, superior);
            model.addAttribute("productos", productos);
        }
        //Se devuelven los valores para que el formulario los siga mostrando
        model.addAttribute("idCategoriaFiltro", idCategoria);
        model.addAttribute("tipoPiel", piel);
        model.addAttribute("precioInf", precioInf);
        model.addAttribute("precioSup", precioSup);
        var categorias = categoriaService.getCategorias(true);
        model.addAttribute("categorias", categorias);
        cargarFavoritos(model);
        return "consultas/listado";
    }

    //HU4 y HU13: información detallada de un producto con sus reseñas
    @GetMapping("/detalle/{idProducto}")
    public String detalle(@PathVariable("idProducto") Integer idProducto, Model model) {
        var productoOptional = productoService.getProducto(idProducto);
        if (productoOptional.isEmpty() || !productoOptional.get().isActivo()) {
            return "redirect:/consultas/listado";
        }
        model.addAttribute("producto", productoOptional.get());

        var resenas = resenaService.getResenas(idProducto);
        double promedio = resenaService.getPromedio(resenas);
        model.addAttribute("resenas", resenas);
        model.addAttribute("promedio", String.format("%.1f", promedio));
        model.addAttribute("estrellas", (int) (promedio + 0.5));

        //Obtención del usuario autenticado (si no inició sesión, no se encuentra)
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        var usuarioOpt = usuarioService.getUsuarioPorCorreo(auth.getName());
        boolean compro = false;
        boolean yaReseno = false;
        boolean esFavorito = false;

        if (usuarioOpt.isPresent()) {
            Integer idUsuario = usuarioOpt.get().getIdUsuario();

            compro = resenaService.compro(idUsuario, idProducto);
            yaReseno = resenaService.yaReseno(idUsuario, idProducto);

            esFavorito = favoritoService.yaEsFavorito(idUsuario, idProducto);
        }
        model.addAttribute("compro", compro);
        model.addAttribute("yaReseno", yaReseno);
        model.addAttribute("esFavorito", esFavorito);
        return "consultas/detalle";
    }

    // HU12: cargar los favoritos del cliente en el catálogo
    private void cargarFavoritos(Model model) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth != null && auth.isAuthenticated()
                && !auth.getName().equals("anonymousUser")) {

            var usuarioOpt = usuarioService.getUsuarioPorCorreo(auth.getName());

            if (usuarioOpt.isPresent()) {
                Integer idUsuario = usuarioOpt.get().getIdUsuario();

                var favoritos = favoritoService.getFavoritos(idUsuario)
                        .stream()
                        .map(f -> f.getProducto().getIdProducto())
                        .collect(java.util.stream.Collectors.toSet());

                model.addAttribute("favoritos", favoritos);
            }
        }
    }
}
