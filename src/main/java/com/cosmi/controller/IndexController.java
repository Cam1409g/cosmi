package com.cosmi.controller;

import com.cosmi.service.CategoriaService;
import com.cosmi.service.ProductoService;
import com.cosmi.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
public class IndexController {

    //Se enlaza con la capa de servicio
    private final ProductoService productoService;
    private final CategoriaService categoriaService;
    private final UsuarioService usuarioService;

    @GetMapping("/")
    public String inicio(Model model) {
        var productos = productoService.getProductos(true);
        model.addAttribute("productos", productos);
        var categorias = categoriaService.getCategorias(true);
        model.addAttribute("categorias", categorias);

        //HU14: recomendaciones si inició sesión (si no, el usuario no se encuentra)
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        var usuarioOpt = usuarioService.getUsuarioPorCorreo(auth.getName());
        if (usuarioOpt.isPresent()) {
            String tipoPiel = usuarioOpt.get().getTipoPiel();
            if (tipoPiel == null) {
                model.addAttribute("sinTipoPiel", true);
            } else {
                model.addAttribute("tipoPielUsuario", tipoPiel);
                model.addAttribute("recomendados", productoService.getRecomendados(tipoPiel));
            }
        }
        return "index";
    }

    //Página de acceso denegado: acepta GET y POST, porque Spring Security
    @RequestMapping("/acceso_denegado")
    public String accesoDenegado() {
        return "acceso_denegado";
    }
}
