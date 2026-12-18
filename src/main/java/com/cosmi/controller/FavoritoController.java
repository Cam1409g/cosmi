package com.cosmi.controller;

import org.springframework.context.i18n.LocaleContextHolder;
import com.cosmi.service.FavoritoService;
import com.cosmi.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// HU12: favoritos del cliente. Las tres rutas son solo para CLIENTE en la tabla ruta.
@Controller
@RequiredArgsConstructor
@RequestMapping("/favorito")
public class FavoritoController {

    private final FavoritoService favoritoService;
    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    // http://localhost:8080/favorito/misFavoritos
    @GetMapping("/misFavoritos")
    public String misFavoritos(Model model) {
        Integer idUsuario = usuarioService.getIdUsuarioActual();
        model.addAttribute("favoritos", favoritoService.getFavoritos(idUsuario));
        return "favorito/misFavoritos";
    }

    // Agrega o quita el producto (el corazón del catálogo y el botón del detalle)
    @PostMapping("/agregar")
    public String agregar(@RequestParam Integer idProducto,
            @RequestParam(required = false) String retorno,
            RedirectAttributes redirectAttributes) {
        Integer idUsuario = usuarioService.getIdUsuarioActual();
        try {
            boolean agregado = favoritoService.alternar(idUsuario, idProducto);
            String clave = agregado ? "favorito.agregado" : "favorito.quitado";
            redirectAttributes.addFlashAttribute("todoOk",
                    messageSource.getMessage(clave, null, LocaleContextHolder.getLocale()));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("favorito.error", null, LocaleContextHolder.getLocale()));
        }
        // Solo se regresa a páginas del catálogo (evita redirigir a otro sitio)
        if (retorno != null && retorno.startsWith("/consultas/") && !retorno.contains("..")) {
            return "redirect:" + retorno;
        }
        return "redirect:/favorito/misFavoritos";
    }

    // Quitar desde la lista de favoritos
    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idProducto, RedirectAttributes redirectAttributes) {
        favoritoService.quitar(usuarioService.getIdUsuarioActual(), idProducto);
        redirectAttributes.addFlashAttribute("todoOk",
                messageSource.getMessage("favorito.quitado", null, LocaleContextHolder.getLocale()));
        return "redirect:/favorito/misFavoritos";
    }
}

