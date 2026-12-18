package com.cosmi.controller;

import com.cosmi.service.ResenaService;
import com.cosmi.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/resena")
public class ResenaController {

    private final ResenaService resenaService;
    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    //HU13: guardar la reseña del cliente
    @PostMapping("/guardar")
    public String guardar(@RequestParam Integer idProducto,
            @RequestParam(required = false) Integer calificacion,
            @RequestParam(required = false) String comentario,
            RedirectAttributes redirectAttributes) {
        //Obtención del usuario autenticado
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Integer idUsuario = usuarioService.getIdUsuario(auth.getName());
        try {
            resenaService.guardar(idUsuario, idProducto, calificacion, comentario);
            redirectAttributes.addFlashAttribute("resenaOk",
                    messageSource.getMessage("resena.guardada", null, LocaleContextHolder.getLocale()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("resenaError",
                    messageSource.getMessage(e.getMessage(), null, LocaleContextHolder.getLocale()));
        }
        return "redirect:/consultas/detalle/" + idProducto;
    }
}

