package com.cosmi.controller;

import org.springframework.context.i18n.LocaleContextHolder;
import com.cosmi.domain.Usuario;
import com.cosmi.service.FavoritoService;
import com.cosmi.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Usuarios: listado, rol y estado (ADMIN) y perfil propio (CLIENTE).
// Cada ruta se protege con su rol en la tabla ruta.
@Controller
@RequestMapping("/usuario")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final FavoritoService favoritoService;
    private final MessageSource messageSource;

    // http://localhost:8080/usuario/perfil
    @GetMapping("/perfil")
    public String perfil() {
        //Se busca el id del usuario que inició sesión
        return "redirect:/usuario/modificar/" + usuarioService.getIdUsuarioActual();
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Usuario usuario,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            // Redirige al formulario de modificación para mostrar errores
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("usuario.error04", null, LocaleContextHolder.getLocale()));
            return "redirect:/usuario/modificar/" + usuario.getIdUsuario();
        }
        usuarioService.actualizarPerfil(usuario);
        redirectAttributes.addFlashAttribute("todoOk",
                messageSource.getMessage("perfil.guardado",
                        null, LocaleContextHolder.getLocale()));
        return "redirect:/usuario/modificar/" + usuario.getIdUsuario();
    }

    @GetMapping("/modificar/{idUsuario}")
    public String modificar(@PathVariable("idUsuario") Integer idUsuario,
            Model model, RedirectAttributes redirectAttributes) {
        Optional<Usuario> usuarioOpt = usuarioService.getUsuario(idUsuario);
        if (usuarioOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("usuario.error01", null, LocaleContextHolder.getLocale()));
            return "redirect:/";
        }
        Usuario usuario = usuarioOpt.get();
        usuario.setContrasena("");
        model.addAttribute("usuario", usuario);
        //HU12: en el perfil se muestran los favoritos (como en Figma)
        model.addAttribute("favoritos", favoritoService.getFavoritos(idUsuario));
        return "/usuario/modifica";
    }

    //HU19: listado de usuarios con buscador
    // http://localhost:8080/usuario/listado
    @GetMapping("/listado")
    public String listado(@RequestParam(required = false) String buscar, Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        model.addAttribute("usuarios", usuarioService.getUsuarios(buscar));
        model.addAttribute("idsAdmin", usuarioService.getIdsAdmin());
        model.addAttribute("buscar", buscar);
        model.addAttribute("correoActual", auth.getName());
        return "usuario/listado";
    }

    //HU19: cambiar el rol de un usuario
    @PostMapping("/rol")
    public String cambiarRol(@RequestParam Integer idUsuario, @RequestParam String rol,
            RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String titulo = "todoOk";
        String mensaje = "adminUsuario.rolActualizado";
        try {
            usuarioService.cambiarRol(idUsuario, rol, auth.getName());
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
                messageSource.getMessage(mensaje, null, LocaleContextHolder.getLocale()));
        return "redirect:/usuario/listado";
    }

    //HU19: activar o desactivar un usuario
    @PostMapping("/estado")
    public String cambiarEstado(@RequestParam Integer idUsuario,
            RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String titulo = "todoOk";
        String mensaje = "adminUsuario.estadoActualizado";
        try {
            usuarioService.cambiarEstado(idUsuario, auth.getName());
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
                messageSource.getMessage(mensaje, null, LocaleContextHolder.getLocale()));
        return "redirect:/usuario/listado";
    }
}




