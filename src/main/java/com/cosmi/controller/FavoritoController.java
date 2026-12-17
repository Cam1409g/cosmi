package com.cosmi.controller;

import com.cosmi.service.FavoritoService;
import com.cosmi.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/favorito")
public class FavoritoController {

    private final FavoritoService favoritoService;
    private final UsuarioService usuarioService;

    // HU12: mostrar los favoritos del cliente
    @GetMapping("/misFavoritos")
    public String misFavoritos(Model model) {
        Integer idUsuario = usuarioService.getIdUsuarioActual();

        model.addAttribute("favoritos",
                favoritoService.getFavoritos(idUsuario));

        return "favorito/misFavoritos";
    }

    // HU12: agregar o quitar un producto de favoritos
    @PostMapping("/agregar")
    public String agregar(@RequestParam Integer idProducto,
            @RequestParam(required = false) String retorno,
            RedirectAttributes redirectAttributes) {

        Integer idUsuario = usuarioService.getIdUsuarioActual();

        try {
            boolean agregado = favoritoService.agregar(idUsuario, idProducto);

            if (agregado) {
                redirectAttributes.addFlashAttribute("todoOk",
                        "Producto agregado a favoritos.");
            } else {
                redirectAttributes.addFlashAttribute("todoOk",
                        "Producto eliminado de favoritos.");
            }

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error",
                    "No se pudo actualizar el producto en favoritos.");
        }

        // Validar que el retorno sea una ruta interna permitida
        if (retorno != null && retorno.startsWith("/consultas/")
                && !retorno.startsWith("//") && !retorno.contains("..")) {
            return "redirect:" + retorno;
        }

        return "redirect:/favorito/misFavoritos";
    }

    // HU12: quitar un producto de favoritos
    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idProducto,
            RedirectAttributes redirectAttributes) {

        Integer idUsuario = usuarioService.getIdUsuarioActual();

        favoritoService.eliminar(idUsuario, idProducto);

        redirectAttributes.addFlashAttribute("todoOk",
                "Producto eliminado de favoritos.");

        return "redirect:/favorito/misFavoritos";
    }
}
