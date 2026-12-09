package com.cosmi.controller;

import com.cosmi.service.UsuarioAdminService;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// HU19. La ruta /admin/** ya exige el rol ADMIN en la tabla ruta
@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/usuarios")
public class UsuarioAdminController {

    private final UsuarioAdminService usuarioAdminService;
    private final MessageSource messageSource;

    // http://localhost:8080/admin/usuarios
    @GetMapping
    public String listado(Model model, Authentication auth) {
        model.addAttribute("usuarios", usuarioAdminService.listar());
        model.addAttribute("correoActual", auth.getName());
        return "admin/usuarios";
    }

    @PostMapping("/rol")
    public String cambiarRol(@RequestParam Integer idUsuario, @RequestParam String rol,
            Authentication auth, RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String mensaje = "adminUsuario.rolActualizado";
        try {
            usuarioAdminService.cambiarRol(idUsuario, rol, auth.getName());
        } catch (IllegalArgumentException e) {
            titulo = "error";
            mensaje = "adminUsuario.error.noExiste";
        } catch (IllegalStateException e) {
            titulo = "error";
            mensaje = "adminUsuario.error.propio";
        } catch (Exception e) {
            titulo = "error";
            mensaje = "adminUsuario.error.general";
        }
        redirectAttributes.addFlashAttribute(titulo,
                messageSource.getMessage(mensaje, null, Locale.getDefault()));
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/estado")
    public String cambiarEstado(@RequestParam Integer idUsuario,
            Authentication auth, RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String mensaje = "adminUsuario.estadoActualizado";
        try {
            usuarioAdminService.cambiarEstado(idUsuario, auth.getName());
        } catch (IllegalArgumentException e) {
            titulo = "error";
            mensaje = "adminUsuario.error.noExiste";
        } catch (IllegalStateException e) {
            titulo = "error";
            mensaje = "adminUsuario.error.propio";
        } catch (Exception e) {
            titulo = "error";
            mensaje = "adminUsuario.error.general";
        }
        redirectAttributes.addFlashAttribute(titulo,
                messageSource.getMessage(mensaje, null, Locale.getDefault()));
        return "redirect:/admin/usuarios";
    }
}
